package com.example.poject_a.dao;

import com.example.poject_a.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepo extends JpaRepository<Notification, Long> {

    // 查询用户未读消息数量，用于红点显示
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.userId = :userId AND n.isRead = 0")
    int countUnreadByUserId(Long userId);

    // 查询用户所有消息，按时间倒序，用于消息列表展示
    List<Notification> findByUserIdOrderByCreateTimeDesc(Long userId);

    // 标记消息为已读，返回受影响行数
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = 1 WHERE n.id = :id AND n.userId = :userId")
    int markAsRead(Long id, Long userId);
}