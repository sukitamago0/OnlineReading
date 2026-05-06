package com.example.poject_a.controller;

import com.example.poject_a.entity.Notification;
import com.example.poject_a.service.impl.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@Slf4j
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * 获取未读消息数
     * @param userId 用户ID（从认证中获取）
     * @return 未读消息数
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Integer> getUnreadCount(@RequestParam Long userId) {
        try {
            int count = notificationService.getUnreadCount(userId);
            return ResponseEntity.ok(count);
        } catch (IllegalArgumentException e) {
            log.warn("获取未读数失败: userId={}, error={}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            log.error("获取未读数异常: userId={}, error={}", userId, e.getMessage(), e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 获取用户所有通知
     * @param userId 用户ID
     * @return 通知列表
     */
    @GetMapping("/list")
    public ResponseEntity<List<Notification>> getNotifications(@RequestParam Long userId) {
        try {
            List<Notification> notifications = notificationService.getNotifications(userId);
            return ResponseEntity.ok(notifications);
        } catch (IllegalArgumentException e) {
            log.warn("获取通知列表失败: userId={}, error={}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            log.error("获取通知列表异常: userId={}, error={}", userId, e.getMessage(), e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 标记消息为已读
     * @param id 通知ID
     * @param userId 用户ID
     * @return 操作结果
     */
    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, @RequestParam Long userId) {
        try {
            notificationService.markAsRead(id, userId);
            return ResponseEntity.ok().build();
        } catch (IllegalStateException e) {
            log.warn("标记已读失败: id={}, userId={}, error={}", id, userId, e.getMessage());
            return ResponseEntity.status(404).build();
        } catch (Exception e) {
            log.error("标记已读异常: id={}, userId={}, error={}", id, userId, e.getMessage(), e);
            return ResponseEntity.status(500).build();
        }
    }
}