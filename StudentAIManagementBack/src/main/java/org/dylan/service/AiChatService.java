package org.dylan.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dylan.aspect.ToolCallAspect;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * AI对话服务 - 基于Spring AI ChatClient + Function Calling
 * 通过ChatClient实现带有工具调用能力的智能体
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final ChatClient studentAgentClient;
    private final ChatSessionService chatSessionService;

    /**
     * 同步对话（带会话ID，保持上下文）
     *
     * @param sessionId   会话ID，用于保持对话上下文
     * @param userMessage 用户消息
     * @return AI响应内容
     */
    public String chat(String sessionId, String userMessage) {
        try {
            log.info("收到对话请求 - sessionId: {}, message: {}", sessionId, userMessage);

            // 如果没有提供sessionId，创建新会话
            if (sessionId == null || sessionId.isEmpty()) {
                sessionId = chatSessionService.createSession().getSessionId();
            } else {
                // 确保会话存在
                chatSessionService.ensureSessionExists(sessionId);
            }

            // 设置当前会话ID给工具调用切面使用
            ToolCallAspect.setSessionId(sessionId);

            // 更新会话标题（如果是新对话）
            chatSessionService.updateTitleIfNeeded(sessionId, userMessage);

            final String finalSessionId = sessionId;
            String content = studentAgentClient.prompt()
                    .user(userMessage)
                    .advisors(advisor -> advisor
                            .param(ChatMemory.CONVERSATION_ID, finalSessionId))
                    .call()
                    .content();

            log.info("AI响应: {}", content);
            return content;

        } catch (Exception e) {
            log.error("调用AI失败", e);
            return "抱歉，处理您的请求时出现错误: " + e.getMessage();
        } finally {
            // 清除ThreadLocal中的会话ID
            ToolCallAspect.clearSessionId();
        }
    }


    /**
     * 流式对话（带会话ID，保持上下文）
     *
     * 通过 ReactorContextConfig 的 onScheduleHook 实现 sessionId 跨线程传播
     * 使用 doOnSubscribe 确保在流订阅时才设置 sessionId
     *
     * @param sessionId   会话ID，用于保持对话上下文
     * @param userMessage 用户消息
     * @return AI响应流
     */
    public Flux<String> chatStream(String sessionId, String userMessage) {
        log.info("========== 开始流式对话 ==========");
        log.info("sessionId: {}", sessionId);
        log.info("userMessage: {}", userMessage);
        log.info("当前线程: {}", Thread.currentThread().getName());

        // 如果没有提供sessionId，创建新会话
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = chatSessionService.createSession().getSessionId();
            log.info("创建新会话: {}", sessionId);
        } else {
            // 确保会话存在
            chatSessionService.ensureSessionExists(sessionId);
        }

        // 更新会话标题（如果是新对话）
        chatSessionService.updateTitleIfNeeded(sessionId, userMessage);

        final String finalSessionId = sessionId;

        // 使用 Flux.using 来管理 sessionId 的生命周期
        // 这样可以确保 sessionId 在整个流执行期间都可用
        return Flux.using(
                () -> {
                    // 资源获取：设置 sessionId
                    ToolCallAspect.setSessionId(finalSessionId);
                    log.info(">>> [资源获取] 设置 sessionId: {}, 线程: {}",
                            finalSessionId, Thread.currentThread().getName());
                    return finalSessionId;
                },
                sid -> {
                    // 资源使用：执行 AI 调用
                    return studentAgentClient.prompt()
                            .user(userMessage)
                            .advisors(advisor -> advisor
                                    .param(ChatMemory.CONVERSATION_ID, sid))
                            .stream()
                            .content();
                },
                sid -> {
                    // 资源清理：清除 sessionId
                    ToolCallAspect.clearSessionId();
                    log.info(">>> [资源清理] 清除 sessionId: {}, 线程: {}",
                            sid, Thread.currentThread().getName());
                }
        ).doOnNext(content -> log.debug("AI 响应片段: {}", content))
         .doFinally(signalType -> {
             log.info("========== 流式对话完成 ==========");
             log.info("sessionId: {}, signal: {}", finalSessionId, signalType);
             log.info("完成线程: {}", Thread.currentThread().getName());
         });
    }

}
