package org.dylan.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dylan.config.PersistentChatMemoryRepository;
import org.dylan.dto.response.ChatMessageResponse;
import org.dylan.dto.response.ChatSessionResponse;
import org.dylan.entity.ChatMessage;
import org.dylan.entity.ChatSession;
import org.dylan.repository.ChatMessageRepository;
import org.dylan.repository.ChatSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 聊天会话服务
 * 管理会话列表和消息历史（工具调用已整合为消息）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionService {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final PersistentChatMemoryRepository persistentChatMemoryRepository;

    /**
     * 创建新会话
     */
    @Transactional
    public ChatSessionResponse createSession() {
        String sessionId = persistentChatMemoryRepository.createNewSession();
        ChatSession session = chatSessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new RuntimeException("创建会话失败"));
        return toSessionResponse(session);
    }

    /**
     * 获取所有会话列表
     */
    @Transactional(readOnly = true)
    public List<ChatSessionResponse> listSessions() {
        List<ChatSession> sessions = chatSessionRepository.findAllByOrderByCreateTimeDesc();
        return sessions.stream()
                .map(this::toSessionResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取活跃会话列表
     */
    @Transactional(readOnly = true)
    public List<ChatSessionResponse> listActiveSessions() {
        List<ChatSession> sessions = chatSessionRepository.findByStatusOrderByCreateTimeDesc("ACTIVE");
        return sessions.stream()
                .map(this::toSessionResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取最近活跃的会话（按更新时间排序）
     */
    @Transactional(readOnly = true)
    public Optional<ChatSessionResponse> getLatestActiveSession() {
        return chatSessionRepository.findFirstByStatusOrderByUpdateTimeDesc("ACTIVE")
                .map(this::toSessionResponse);
    }

    /**
     * 获取会话详情
     */
    @Transactional(readOnly = true)
    public Optional<ChatSessionResponse> getSession(String sessionId) {
        return chatSessionRepository.findBySessionId(sessionId)
                .map(this::toSessionResponse);
    }

    /**
     * 获取会话消息列表（包含普通消息和工具调用消息）
     */
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(String sessionId) {
        List<ChatMessage> messages = chatMessageRepository.findBySessionIdOrderByMessageOrder(sessionId);
        return messages.stream()
                .map(this::toMessageResponse)
                .collect(Collectors.toList());
    }

    /**
     * 删除会话
     */
    @Transactional
    public void deleteSession(String sessionId) {
        // 删除会话（会级联删除消息，工具调用消息也会一起删除）
        persistentChatMemoryRepository.deleteByConversationId(sessionId);
        log.info("删除会话成功: sessionId={}", sessionId);
    }

    /**
     * 归档会话
     */
    @Transactional
    public Optional<ChatSessionResponse> archiveSession(String sessionId) {
        return chatSessionRepository.findBySessionId(sessionId).map(session -> {
            session.setStatus("ARCHIVED");
            chatSessionRepository.save(session);
            log.info("归档会话成功: sessionId={}", sessionId);
            return toSessionResponse(session);
        });
    }

    /**
     * 更新会话标题
     */
    @Transactional
    public Optional<ChatSessionResponse> updateSessionTitle(String sessionId, String title) {
        return chatSessionRepository.findBySessionId(sessionId).map(session -> {
            String truncatedTitle = title.length() > 50 ? title.substring(0, 50) + "..." : title;
            session.setTitle(truncatedTitle);
            chatSessionRepository.save(session);
            log.info("更新会话标题: sessionId={}, title={}", sessionId, truncatedTitle);
            return toSessionResponse(session);
        });
    }

    /**
     * 确保会话存在
     */
    @Transactional
    public void ensureSessionExists(String sessionId) {
        persistentChatMemoryRepository.ensureSessionExists(sessionId);
    }

    /**
     * 更新会话标题（如果是新对话）
     */
    @Transactional
    public void updateTitleIfNeeded(String sessionId, String firstUserMessage) {
        persistentChatMemoryRepository.updateSessionTitle(sessionId, firstUserMessage);
    }

    // ========== 转换方法 ==========

    private ChatSessionResponse toSessionResponse(ChatSession session) {
        ChatSessionResponse response = new ChatSessionResponse();
        response.setId(session.getId());
        response.setSessionId(session.getSessionId());
        response.setTitle(session.getTitle());
        response.setMessageCount(session.getMessageCount());
        response.setStatus(session.getStatus());
        response.setCreateTime(session.getCreateTime());
        response.setUpdateTime(session.getUpdateTime());
        return response;
    }

    private ChatMessageResponse toMessageResponse(ChatMessage message) {
        ChatMessageResponse response = new ChatMessageResponse();
        response.setId(message.getId());
        response.setSessionId(message.getSessionId());
        response.setRole(message.getRole());
        response.setContent(message.getContent());
        response.setMessageOrder(message.getMessageOrder());
        response.setCreateTime(message.getCreateTime());
        // 工具调用相关字段
        response.setToolName(message.getToolName());
        response.setToolArgs(message.getToolArgs());
        response.setStatus(message.getStatus());
        response.setErrorMessage(message.getErrorMessage());
        response.setDurationMs(message.getDurationMs());
        return response;
    }
}
