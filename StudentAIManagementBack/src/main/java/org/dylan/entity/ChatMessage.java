package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 聊天消息实体类
 * 对应数据库表: chat_message
 * 支持普通消息和工具调用消息
 */
@Data
@Entity
@Table(name = "chat_message", indexes = {
    @Index(name = "idx_msg_session_id", columnList = "session_id"),
    @Index(name = "idx_msg_order", columnList = "session_id, message_order")
})
public class ChatMessage {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联会话ID
     */
    @Column(name = "session_id", nullable = false, length = 64)
    private String sessionId;

    /**
     * 消息角色: user/assistant/system/tool
     * tool: 工具调用消息，通过 status 区分状态 (pending/SUCCESS/FAILED)
     */
    @Column(nullable = false, length = 20)
    private String role;

    /**
     * 消息内容（普通消息为文本，tool消息为工具返回结果）
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 消息顺序
     */
    @Column(name = "message_order", nullable = false)
    private Integer messageOrder = 0;

    // ========== 工具调用相关字段（仅当 role=tool 时使用）==========

    /**
     * 工具名称（仅tool消息）
     */
    @Column(name = "tool_name", length = 100)
    private String toolName;

    /**
     * 工具参数JSON（仅tool消息）
     */
    @Column(name = "tool_args", columnDefinition = "TEXT")
    private String toolArgs;

    /**
     * 工具执行状态: SUCCESS/FAILED（仅tool消息）
     */
    @Column(length = 20)
    private String status;

    /**
     * 错误信息（仅tool消息，失败时记录）
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * 执行耗时毫秒（仅tool消息）
     */
    @Column(name = "duration_ms")
    private Long durationMs;

    // ========== 通用字段 ==========

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
