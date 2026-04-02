package org.dylan.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天会话响应DTO
 */
@Data
public class ChatSessionResponse {
    private Long id;
    private String sessionId;
    private String title;
    private Integer messageCount;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
