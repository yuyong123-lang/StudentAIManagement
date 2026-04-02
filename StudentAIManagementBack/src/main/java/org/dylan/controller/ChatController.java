package org.dylan.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dylan.common.result.Result;
import org.dylan.dto.request.ChatRequest;
import org.dylan.dto.response.ChatMessageResponse;
import org.dylan.dto.response.ChatSessionResponse;
import org.dylan.event.ToolCallEvent;
import org.dylan.service.AiChatService;
import org.dylan.service.ChatSessionService;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI对话控制器 - 基于Spring AI Function Calling
 * 支持会话上下文保持和工具调用记录
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final AiChatService aiChatService;
    private final ChatSessionService chatSessionService;

    // 存储SSE连接，用于推送工具调用事件
    private final Map<String, SseEmitter> sseEmitters = new ConcurrentHashMap<>();

    // ========== 会话管理API ==========

    /**
     * 获取所有会话列表
     */
    @GetMapping("/sessions")
    public Result<List<ChatSessionResponse>> listSessions() {
        return Result.success(chatSessionService.listSessions());
    }

    /**
     * 获取活跃会话列表
     */
    @GetMapping("/sessions/active")
    public Result<List<ChatSessionResponse>> listActiveSessions() {
        return Result.success(chatSessionService.listActiveSessions());
    }

    /**
     * 获取最近活跃的会话
     */
    @GetMapping("/sessions/latest")
    public Result<ChatSessionResponse> getLatestSession() {
        return chatSessionService.getLatestActiveSession()
                .map(Result::success)
                .orElse(Result.success(null));
    }

    /**
     * 创建新会话
     */
    @PostMapping("/sessions")
    public Result<ChatSessionResponse> createSession() {
        return Result.success(chatSessionService.createSession());
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/sessions/{sessionId}")
    public Result<ChatSessionResponse> getSession(@PathVariable String sessionId) {
        return chatSessionService.getSession(sessionId)
                .map(Result::success)
                .orElse(Result.error("会话不存在"));
    }

    /**
     * 获取会话消息列表（包含普通消息和工具调用消息）
     */
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<ChatMessageResponse>> getSessionMessages(@PathVariable String sessionId) {
        return Result.success(chatSessionService.getMessages(sessionId));
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> deleteSession(@PathVariable String sessionId) {
        chatSessionService.deleteSession(sessionId);
        return Result.success();
    }

    /**
     * 归档会话
     */
    @PutMapping("/sessions/{sessionId}/archive")
    public Result<ChatSessionResponse> archiveSession(@PathVariable String sessionId) {
        return chatSessionService.archiveSession(sessionId)
                .map(Result::success)
                .orElse(Result.error("会话不存在"));
    }

    /**
     * 更新会话标题
     */
    @PutMapping("/sessions/{sessionId}/title")
    public Result<ChatSessionResponse> updateSessionTitle(
            @PathVariable String sessionId,
            @RequestBody Map<String, String> body) {
        String title = body.get("title");
        if (title == null || title.isEmpty()) {
            return Result.error("标题不能为空");
        }
        return chatSessionService.updateSessionTitle(sessionId, title)
                .map(Result::success)
                .orElse(Result.error("会话不存在"));
    }

    // ========== 对话API ==========

    /**
     * 同步对话
     * 支持通过sessionId保持对话上下文
     *
     * @param request 聊天请求，包含message和可选的sessionId
     * @return AI响应
     */
    @PostMapping
    public Result<ChatResponse> chat(@RequestBody ChatRequest request) {
        // 如果没有提供sessionId，创建新的
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = chatSessionService.createSession().getSessionId();
        }

        String response = aiChatService.chat(sessionId, request.getMessage());

        // 返回响应和sessionId
        ChatResponse chatResponse = new ChatResponse();
        chatResponse.setMessage(response);
        chatResponse.setSessionId(sessionId);

        return Result.success(chatResponse);
    }

    /**
     * 流式对话 (SSE) - 使用SseEmitter实现
     * 支持工具调用事件推送
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStreamV2(
            @RequestParam String message,
            @RequestParam(required = false) String sessionId) {

        // 创建SSE emitter，超时30分钟
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);

        // 如果没有提供sessionId，创建新的
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = chatSessionService.createSession().getSessionId();
        }

        final String finalSessionId = sessionId;

        // 存储emitter用于推送工具事件
        sseEmitters.put(finalSessionId, emitter);

        // 发送sessionId
        try {
            emitter.send(SseEmitter.event()
                    .name("session")
                    .data("{\"sessionId\":\"" + finalSessionId + "\"}"));
        } catch (IOException e) {
            log.error("发送session事件失败", e);
        }

        // 设置超时和完成回调
        emitter.onTimeout(() -> {
            sseEmitters.remove(finalSessionId);
            log.info("SSE连接超时: sessionId={}", finalSessionId);
        });
        emitter.onCompletion(() -> {
            sseEmitters.remove(finalSessionId);
            log.info("SSE连接完成: sessionId={}", finalSessionId);
        });
        emitter.onError(e -> {
            sseEmitters.remove(finalSessionId);
            log.error("SSE连接错误: sessionId={}", finalSessionId, e);
        });

        // 异步处理流式响应
        aiChatService.chatStream(finalSessionId, message)
                .subscribe(
                        content -> {
                            try {
                                emitter.send(SseEmitter.event()
                                        .name("message")
                                        .data(escapeJson(content)));
                            } catch (IOException e) {
                                log.error("发送消息失败", e);
                            }
                        },
                        error -> {
                            log.error("流式响应错误", error);
                            try {
                                emitter.send(SseEmitter.event()
                                        .name("error")
                                        .data("{\"error\":\"" + escapeJson(error.getMessage()) + "\"}"));
                                emitter.complete();
                            } catch (IOException e) {
                                emitter.completeWithError(e);
                            }
                        },
                        () -> {
                            try {
                                emitter.send(SseEmitter.event()
                                        .name("done")
                                        .data("{\"sessionId\":\"" + finalSessionId + "\"}"));
                                emitter.complete();
                            } catch (IOException e) {
                                log.error("发送完成事件失败", e);
                                emitter.completeWithError(e);
                            }
                        }
                );

        return emitter;
    }

    // ========== 工具调用事件监听 ==========

    /**
     * 监听工具调用事件，推送给对应的SSE客户端
     */
    @EventListener
    public void handleToolCallEvent(ToolCallEvent event) {
        String sessionId = event.getSessionId();
        SseEmitter emitter = sseEmitters.get(sessionId);

        if (emitter != null) {
            try {
                String eventName = event.isStart() ? "tool_call" : "tool_result";
                String data = buildToolEventData(event);
                emitter.send(SseEmitter.event()
                        .name(eventName)
                        .data(data));
                log.debug("推送工具事件: sessionId={}, event={}", sessionId, eventName);
            } catch (IOException e) {
                log.error("推送工具事件失败: sessionId={}", sessionId, e);
            }
        }
    }

    /**
     * 构建工具事件数据
     */
    private String buildToolEventData(ToolCallEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"toolName\":\"").append(event.getToolName()).append("\"");
        sb.append(",\"isStart\":").append(event.isStart());

        if (event.getToolArgs() != null) {
            sb.append(",\"args\":").append(event.getToolArgs());
        }
        if (!event.isStart()) {
            sb.append(",\"status\":\"").append(event.getStatus()).append("\"");
            if (event.getToolResult() != null) {
                sb.append(",\"result\":").append(escapeJsonString(event.getToolResult()));
            }
            if (event.getErrorMessage() != null) {
                sb.append(",\"errorMessage\":\"").append(escapeJsonString(event.getErrorMessage())).append("\"");
            }
            if (event.getDurationMs() != null) {
                sb.append(",\"durationMs\":").append(event.getDurationMs());
            }
        }
        sb.append("}");
        return sb.toString();
    }

    // ========== 辅助方法 ==========

    /**
     * 转义JSON字符串
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * 转义JSON字符串值
     */
    private String escapeJsonString(String text) {
        if (text == null) return "null";
        return "\"" + escapeJson(text) + "\"";
    }

    /**
     * 聊天响应DTO
     */
    @lombok.Data
    public static class ChatResponse {
        private String message;
        private String sessionId;
    }
}
