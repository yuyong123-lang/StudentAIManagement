package org.dylan.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 工具调用事件
 * 用于通知前端工具调用状态
 */
@Getter
public class ToolCallEvent extends ApplicationEvent {

    private final String sessionId;
    private final String toolName;
    private final String toolArgs;
    private final String toolResult;
    private final String status;
    private final String errorMessage;
    private final Long durationMs;
    private final boolean isStart;  // true=开始调用, false=调用完成

    /**
     * 创建工具调用开始事件
     */
    public static ToolCallEvent start(Object source, String sessionId, String toolName, String toolArgs) {
        return new ToolCallEvent(source, sessionId, toolName, toolArgs, null, "START", null, null, true);
    }

    /**
     * 创建工具调用完成事件
     */
    public static ToolCallEvent complete(Object source, String sessionId, String toolName,
                                         String toolArgs, String toolResult, Long durationMs) {
        return new ToolCallEvent(source, sessionId, toolName, toolArgs, toolResult, "SUCCESS", null, durationMs, false);
    }

    /**
     * 创建工具调用失败事件
     */
    public static ToolCallEvent failed(Object source, String sessionId, String toolName,
                                       String toolArgs, String errorMessage, Long durationMs) {
        return new ToolCallEvent(source, sessionId, toolName, toolArgs, null, "FAILED", errorMessage, durationMs, false);
    }

    private ToolCallEvent(Object source, String sessionId, String toolName, String toolArgs,
                          String toolResult, String status, String errorMessage, Long durationMs, boolean isStart) {
        super(source);
        this.sessionId = sessionId;
        this.toolName = toolName;
        this.toolArgs = toolArgs;
        this.toolResult = toolResult;
        this.status = status;
        this.errorMessage = errorMessage;
        this.durationMs = durationMs;
        this.isStart = isStart;
    }
}
