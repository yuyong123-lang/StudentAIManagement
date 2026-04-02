package org.dylan.repository;

import org.dylan.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 聊天消息Repository
 */
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    /**
     * 根据会话ID查找消息，按消息顺序排序
     */
    List<ChatMessage> findBySessionIdOrderByMessageOrder(String sessionId);

    /**
     * 根据会话ID统计消息数量
     */
    long countBySessionId(String sessionId);

    /**
     * 根据会话ID删除所有消息
     */
    void deleteBySessionId(String sessionId);

    /**
     * 获取会话的最大消息顺序号
     */
    @Query("SELECT COALESCE(MAX(m.messageOrder), 0) FROM ChatMessage m WHERE m.sessionId = :sessionId")
    int findMaxMessageOrder(@Param("sessionId") String sessionId);
}
