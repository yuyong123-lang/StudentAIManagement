package org.dylan.repository;

import org.dylan.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 聊天会话Repository
 */
@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    /**
     * 根据会话ID查找会话
     */
    Optional<ChatSession> findBySessionId(String sessionId);

    /**
     * 根据状态查找会话，按创建时间倒序
     */
    List<ChatSession> findByStatusOrderByCreateTimeDesc(String status);

    /**
     * 查找所有会话，按创建时间倒序
     */
    List<ChatSession> findAllByOrderByCreateTimeDesc();

    /**
     * 根据状态查找会话，按更新时间倒序（最近活动的在前）
     */
    Optional<ChatSession> findFirstByStatusOrderByUpdateTimeDesc(String status);

    /**
     * 查找最近更新的活跃会话
     */
    Optional<ChatSession> findFirstByStatusNotNullOrderByUpdateTimeDesc();

    /**
     * 检查会话是否存在
     */
    boolean existsBySessionId(String sessionId);

    /**
     * 根据状态删除会话
     */
    void deleteByStatus(String status);
}
