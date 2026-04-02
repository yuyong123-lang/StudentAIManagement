package org.dylan.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天消息响应DTO
 * 支持普通消息和工具调用消息
 */
@Data
public class ChatMessageResponse {
    private Long id;
    private String sessionId;
    private String role;
    private String content;
    private Integer messageOrder;
    private LocalDateTime createTime;

    // ========== 工具调用相关字段（仅当 role=tool 时有值）==========
    // tool 消息通过 status 区分状态: pending(执行中)/SUCCESS(成功)/FAILED(失败)

    /**
     * 工具名称
     */
    private String toolName;

    /**
     * 工具参数JSON
     */
    private String toolArgs;

    /**
     * 执行状态: SUCCESS/FAILED
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 执行耗时(毫秒)
     */
    private Long durationMs;
}
