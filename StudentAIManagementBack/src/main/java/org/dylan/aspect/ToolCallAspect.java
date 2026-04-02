package org.dylan.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dylan.entity.ChatMessage;
import org.dylan.event.ToolCallEvent;
import org.dylan.repository.ChatMessageRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 工具调用切面
 * 拦截所有@Tool注解的方法，将调用记录作为tool消息存入对话历史
 * 统一使用 role="tool" 存储，通过 status 区分状态: pending/SUCCESS/FAILED
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class ToolCallAspect {

    private final ChatMessageRepository chatMessageRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @PostConstruct
    public void init() {
        // 注册 JavaTimeModule 以支持 Java 8 日期时间类型
        objectMapper.registerModule(new JavaTimeModule());
    }

    // 使用 InheritableThreadLocal 存储当前会话ID
    // 支持子线程继承，配合 ReactorContextConfig 的 onScheduleHook 实现跨线程传播
    private static final InheritableThreadLocal<String> currentSessionId = new InheritableThreadLocal<>();

    /**
     * 设置当前线程的会话ID
     */
    public static void setSessionId(String sessionId) {
        currentSessionId.set(sessionId);
    }

    /**
     * 获取当前线程的会话ID
     * 优先从 ThreadLocal 获取，如果没有则返回 null
     */
    public static String getSessionId() {
        return currentSessionId.get();
    }

    /**
     * 清除当前线程的会话ID
     */
    public static void clearSessionId() {
        currentSessionId.remove();
    }

    /**
     * 拦截所有带有@Tool注解的方法
     */
    @Around("@annotation(org.springframework.ai.tool.annotation.Tool)")
    public Object interceptToolCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String sessionId = currentSessionId.get();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Tool toolAnnotation = method.getAnnotation(Tool.class);

        String toolName = method.getName();
        String toolDescription = toolAnnotation != null ? toolAnnotation.description() : "";

        // 序列化参数
        String toolArgs = serializeArgs(joinPoint.getArgs(), signature.getParameterNames());

        log.info("========== 工具调用 ==========");
        log.info("工具名称: {}", toolName);
        log.info("工具描述: {}", toolDescription);
        log.info("sessionId: {}", sessionId);
        log.info("执行线程: {}", Thread.currentThread().getName());
        log.info("参数: {}", toolArgs);

        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;

        // 1. 保存工具调用开始消息
        Long toolCallMessageId = null;
        if (sessionId != null) {
            toolCallMessageId = saveToolCallStart(sessionId, toolName, toolArgs);
            // 发布工具调用开始事件
            eventPublisher.publishEvent(ToolCallEvent.start(this, sessionId, toolName, toolArgs));
        }

        try {
            // 执行工具方法
            result = joinPoint.proceed();
            return result;
        } catch (Throwable e) {
            error = e;
            throw e;
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            String resultJson = null;
            String status;
            String errorMessage = null;

            if (error != null) {
                status = "FAILED";
                errorMessage = error.getMessage();
                log.error("========== 工具调用失败 ==========");
                log.error("工具: {}", toolName);
                log.error("错误: {}", errorMessage);
                log.error("耗时: {}ms", durationMs);
            } else {
                status = "SUCCESS";
                resultJson = serializeResult(result);
                log.info("========== 工具调用成功 ==========");
                log.info("工具: {}", toolName);
                log.info("耗时: {}ms", durationMs);
                log.debug("结果: {}", resultJson);
            }

            // 2. 更新工具调用结果
            if (sessionId != null && toolCallMessageId != null) {
                updateToolCallResult(toolCallMessageId, resultJson, status, errorMessage, durationMs);

                // 发布工具调用完成事件
                if ("SUCCESS".equals(status)) {
                    eventPublisher.publishEvent(ToolCallEvent.complete(
                            this, sessionId, toolName, toolArgs, resultJson, durationMs));
                } else {
                    eventPublisher.publishEvent(ToolCallEvent.failed(
                            this, sessionId, toolName, toolArgs, errorMessage, durationMs));
                }
            }
        }
    }

    /**
     * 保存工具调用开始消息
     * 统一使用 role="tool"
     */
    private Long saveToolCallStart(String sessionId, String toolName, String toolArgs) {
        try {
            int maxOrder = chatMessageRepository.findMaxMessageOrder(sessionId);
            int nextOrder = maxOrder + 1;

            ChatMessage message = new ChatMessage();
            message.setSessionId(sessionId);
            message.setRole("tool");  // 统一使用 tool
            message.setContent("");  // 初始内容为空，执行完成后更新
            message.setMessageOrder(nextOrder);
            message.setToolName(toolName);
            message.setToolArgs(toolArgs);
            message.setStatus("pending");
            message.setErrorMessage(null);
            message.setDurationMs(null);

            ChatMessage saved = chatMessageRepository.save(message);
            log.info("保存工具调用开始消息: sessionId={}, toolName={}, messageId={}, order={}",
                    sessionId, toolName, saved.getId(), nextOrder);
            return saved.getId();
        } catch (Exception e) {
            log.error("保存工具调用开始消息失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 更新工具调用消息的结果
     */
    private void updateToolCallResult(Long toolCallMessageId, String toolResult,
                                      String status, String errorMessage, Long durationMs) {
        try {
            chatMessageRepository.findById(toolCallMessageId).ifPresent(message -> {
                // 更新内容为工具返回结果
                String content = toolResult;
                if (content == null || content.isEmpty()) {
                    content = errorMessage != null ? errorMessage : "";
                }
                message.setContent(content);
                message.setStatus(status);
                message.setErrorMessage(errorMessage);
                message.setDurationMs(durationMs);

                chatMessageRepository.save(message);
                log.info("更新工具调用结果: messageId={}, status={}, durationMs={}",
                        toolCallMessageId, status, durationMs);
            });
        } catch (Exception e) {
            log.error("更新工具调用结果失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 序列化参数
     */
    private String serializeArgs(Object[] args, String[] paramNames) {
        try {
            if (args == null || args.length == 0) {
                return "{}";
            }
            var paramMap = new java.util.LinkedHashMap<String, Object>();
            for (int i = 0; i < args.length; i++) {
                String name = (paramNames != null && i < paramNames.length) ? paramNames[i] : "arg" + i;
                paramMap.put(name, args[i]);
            }
            return objectMapper.writeValueAsString(paramMap);
        } catch (Exception e) {
            log.error("序列化参数失败: {}", e.getMessage(), e);
            return "{\"error\": \"Failed to serialize arguments\"}";
        }
    }

    /**
     * 序列化结果
     */
    private String serializeResult(Object result) {
        try {
            if (result == null) {
                return "null";
            }
            // 限制结果长度
            String json = objectMapper.writeValueAsString(result);
            return json;
        } catch (Exception e) {
            log.error("序列化结果失败: {}", e.getMessage(), e);
            return String.valueOf(result);
        }
    }
}
