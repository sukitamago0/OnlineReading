package com.example.poject_a.service.impl;

import com.example.poject_a.dao.BookRepo;
import com.example.poject_a.dao.NotificationRepo;
import com.example.poject_a.dao.UserRepo;
import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.Notification;
import com.example.poject_a.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class NotificationService {

    @Autowired
    private NotificationRepo notificationRepository;

    @Autowired
    private BookRepo bookRepository;

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * 发送评论通知
     * @param bookId 书籍ID
     * @param commenterId 评论者ID
     * @param commentContent 评论内容
     * @param commentId 评论ID（related_id）
     * @throws IllegalArgumentException 若书籍或用户不存在
     */
    @Transactional
    public void sendCommentNotification(Long bookId, Long commenterId, String commentContent, Long commentId) {
        try {
            // 查询书籍，获取作者ID和书名
            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new IllegalArgumentException("书籍不存在: " + bookId));
            if (book.getUserId() == null) {
                log.info("书籍 {} 无作者，无需通知", bookId);
                return;
            }

            // 查询评论者用户名
            User commenter = userRepository.findById(commenterId)
                    .orElseThrow(() -> new IllegalArgumentException("评论者不存在: " + commenterId));

            // 构造消息内容，前端已限制长度，此处再截断确保不超过 255
            String content = String.format("%s评论了你的书《%s》：%s",
                    commenter.getUsername(), book.getTitle(), commentContent);
            if (content.length() > 255) {
                content = content.substring(0, 252) + "...";
            }

            // 创建通知实体
            Notification notification = new Notification();
            notification.setUserId(book.getUserId());
            notification.setType(Notification.NotificationType.COMMENT);
            notification.setRelatedId(commentId);
            notification.setContent(content);
            notification.setIsRead(0);
            notification.setCreateTime(new Date().toInstant());

            // 保存通知
            notification = notificationRepository.save(notification);
            log.info("通知保存成功: notificationId={}", notification.getId());

            // 构造 DTO 并通过 WebSocket 推送
            NotificationDTO dto = new NotificationDTO(
                    notification.getId(), content, 0, bookId);
            messagingTemplate.convertAndSendToUser(
                    book.getUserId().toString(), "/notifications", dto);
            log.info("通知推送成功: userId={}, bookId={}", book.getUserId(), bookId);

        } catch (IllegalArgumentException e) {
            log.error("参数错误: {}", e.getMessage());
            throw e; // 抛出给上层处理
        } catch (Exception e) {
            log.error("发送通知失败: bookId={}, commenterId={}, error={}", bookId, commenterId, e.getMessage(), e);
            throw new RuntimeException("发送通知失败", e);
        }
    }

    /**
     * 获取用户未读消息数
     * @param userId 用户ID
     * @return 未读消息数
     */
    public int getUnreadCount(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return notificationRepository.countUnreadByUserId(userId);
    }

    /**
     * 获取用户所有通知
     * @param userId 用户ID
     * @return 通知列表
     */
    public List<Notification> getNotifications(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return notificationRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }

    /**
     * 标记消息为已读
     * @param notificationId 通知ID
     * @param userId 用户ID
     * @throws IllegalStateException 若消息不存在或不属于该用户
     */
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        try {
            int updated = notificationRepository.markAsRead(notificationId, userId);
            if (updated == 0) {
                throw new IllegalStateException("消息不存在或无权限: " + notificationId);
            }
            log.info("消息标记已读: notificationId={}, userId={}", notificationId, userId);
        } catch (Exception e) {
            log.error("标记已读失败: notificationId={}, userId={}, error={}", notificationId, userId, e.getMessage(), e);
            throw new RuntimeException("标记已读失败", e);
        }
    }
}

/**
 * DTO 用于 WebSocket 推送
 */
record NotificationDTO(Long notificationId, String content, int isRead, Long bookId) {}