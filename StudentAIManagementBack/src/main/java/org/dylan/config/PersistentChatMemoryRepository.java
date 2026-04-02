package org.dylan.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dylan.entity.ChatMessage;
import org.dylan.entity.ChatSession;
import org.dylan.repository.ChatMessageRepository;
import org.dylan.repository.ChatSessionRepository;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 持久化ChatMemory实现
 * 将消息持久化到数据库，支持会话恢复
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PersistentChatMemoryRepository implements ChatMemoryRepository {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取所有会话ID
     */
    @Override
    @Transactional(readOnly = true)
    public List<String> findConversationIds() {
        List<String> sessionIds = chatSessionRepository.findAll().stream()
                .map(ChatSession::getSessionId)
                .toList();
        log.debug("获取所有会话ID: count={}", sessionIds.size());
        return sessionIds;
    }

    /**
     * 根据会话ID获取所有消息
     */
    @Override
    @Transactional(readOnly = true)
    public List<Message> findByConversationId(String conversationId) {
        List<ChatMessage> chatMessages = chatMessageRepository.findBySessionIdOrderByMessageOrder(conversationId);

        List<Message> messages = new ArrayList<>();
        for (ChatMessage chatMessage : chatMessages) {
            Message message = convertToMessage(chatMessage);
            if (message != null) {
                messages.add(message);
            }
        }

        log.debug("从数据库加载消息: sessionId={}, count={}", conversationId, messages.size());
        return messages;
    }

    /**
     * 保存会话消息（追加模式）
     * 只追加新消息，不删除已有消息
     * 工具消息（tool_call, tool_result）由 ToolCallAspect 独立管理
     */
    @Override
    @Transactional
    public void saveAll(String conversationId, List<Message> messages) {
        log.info(">>> saveAll 被调用: conversationId={}, messageCount={}", conversationId, messages.size());

        // 确保会话存在
        ensureSessionExists(conversationId);

        // 获取当前最大 order
        int maxOrder = chatMessageRepository.findMaxMessageOrder(conversationId);
        int order = maxOrder + 1;

        // 获取现有消息的内容（用于去重）
        List<ChatMessage> existingMessages = chatMessageRepository.findBySessionIdOrderByMessageOrder(conversationId);
        Set<String> existingContents = existingMessages.stream()
                .map(ChatMessage::getContent)
                .collect(Collectors.toSet());

        // 只追加新消息（内容去重）
        int savedCount = 0;
        for (Message message : messages) {
            String content = extractContent(message);

            // 跳过已存在的消息
            if (existingContents.contains(content)) {
                log.debug("跳过已存在的消息: role={}", message.getMessageType().name());
                continue;
            }

            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setSessionId(conversationId);
            chatMessage.setRole(message.getMessageType().name().toLowerCase());
            chatMessage.setContent(content);
            chatMessage.setMessageOrder(order++);

            chatMessageRepository.save(chatMessage);
            savedCount++;
            log.info(">>> 保存消息: order={}, role={}, content={}", order - 1,
                    chatMessage.getRole(),
                    content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content);
        }

        // 更新会话消息计数
        if (savedCount > 0) {
            updateSessionMessageCount(conversationId);
        }

        log.info(">>> 保存消息完成: sessionId={}, savedCount={}", conversationId, savedCount);
    }

    /**
     * 删除会话的所有消息
     */
    @Override
    @Transactional
    public void deleteByConversationId(String conversationId) {
        chatMessageRepository.deleteBySessionId(conversationId);
        chatSessionRepository.findBySessionId(conversationId).ifPresent(chatSessionRepository::delete);
        log.info("删除会话及消息: sessionId={}", conversationId);
    }

    /**
     * 确保会话存在
     */
    @Transactional
    public void ensureSessionExists(String sessionId) {
        if (!chatSessionRepository.existsBySessionId(sessionId)) {
            ChatSession session = new ChatSession();
            session.setSessionId(sessionId);
            session.setTitle("新对话");
            session.setStatus("ACTIVE");
            chatSessionRepository.save(session);
            log.info("创建新会话: sessionId={}", sessionId);
        }
    }

    /**
     * 更新会话标题（根据第一条用户消息）
     */
    @Transactional
    public void updateSessionTitle(String sessionId, String title) {
        chatSessionRepository.findBySessionId(sessionId).ifPresent(session -> {
            if ("新对话".equals(session.getTitle())) {
                // 截取前30个字符作为标题
                String truncatedTitle = title.length() > 30 ? title.substring(0, 30) + "..." : title;
                session.setTitle(truncatedTitle);
                chatSessionRepository.save(session);
                log.info("更新会话标题: sessionId={}, title={}", sessionId, truncatedTitle);
            }
        });
    }

    /**
     * 更新会话消息计数和更新时间
     */
    private void updateSessionMessageCount(String sessionId) {
        chatSessionRepository.findBySessionId(sessionId).ifPresent(session -> {
            long count = chatMessageRepository.countBySessionId(sessionId);
            session.setMessageCount((int) count);
            // 显式设置更新时间，确保 updateTime 被更新
            session.setUpdateTime(java.time.LocalDateTime.now());
            chatSessionRepository.save(session);
        });
    }

    /**
     * 从Message中提取内容
     */
    private String extractContent(Message message) {
        if (message instanceof UserMessage userMessage) {
            return userMessage.getText();
        } else if (message instanceof AssistantMessage assistantMessage) {
            return assistantMessage.getText();
        } else if (message instanceof SystemMessage systemMessage) {
            return systemMessage.getText();
        } else if (message instanceof ToolResponseMessage toolResponseMessage) {
            try {
                return objectMapper.writeValueAsString(toolResponseMessage.getResponses());
            } catch (JsonProcessingException e) {
                return toolResponseMessage.getText();
            }
        }
        return message.getText();
    }

    /**
     * 将ChatMessage转换为Spring AI Message
     * 注意：tool/tool_call/tool_result 是自定义角色，仅用于前端展示，
     * 不需要转换为 Spring AI Message（Spring AI 会自动管理工具调用历史）
     */
    private Message convertToMessage(ChatMessage chatMessage) {
        String role = chatMessage.getRole().toUpperCase();
        String content = chatMessage.getContent();

        return switch (role) {
            case "USER" -> new UserMessage(content);
            case "ASSISTANT" -> new AssistantMessage(content);
            case "SYSTEM" -> new SystemMessage(content);
            // tool/tool_call/tool_result 是自定义角色，仅用于前端展示
            // 不转换为 Spring AI Message，让 Spring AI 自动管理工具调用历史
            case "TOOL", "TOOL_CALL", "TOOL_RESULT" -> {
                log.debug("跳过工具消息（前端展示用）: role={}, toolName={}", role, chatMessage.getToolName());
                yield null;
            }
            default -> {
                log.warn("未知的消息角色: {}", role);
                yield null;
            }
        };
    }

    /**
     * 创建新会话
     */
    @Transactional
    public String createNewSession() {
        String sessionId = UUID.randomUUID().toString();
        ChatSession session = new ChatSession();
        session.setSessionId(sessionId);
        session.setTitle("新对话");
        session.setStatus("ACTIVE");
        chatSessionRepository.save(session);
        log.info("创建新会话: sessionId={}", sessionId);
        return sessionId;
    }
}
