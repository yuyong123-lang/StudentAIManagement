package org.dylan.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 聊天会话实体类
 * 对应数据库表: chat_session
 */
@Data
@Entity
@Table(name = "chat_session", indexes = {
    @Index(name = "idx_session_id", columnList = "session_id", unique = true),
    @Index(name = "idx_create_time", columnList = "create_time")
})
public class ChatSession {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 会话唯一标识(UUID)
     */
    @Column(name = "session_id", nullable = false, unique = true, length = 64)
    private String sessionId;

    /**
     * 会话标题
     */
    @Column(length = 255)
    private String title;

    /**
     * 消息数量
     */
    @Column(name = "message_count", nullable = false)
    private Integer messageCount = 0;

    /**
     * 会话状态: ACTIVE-活跃, ARCHIVED-已归档
     */
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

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
