package com.example.poject_a.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;

    @Column(name = "related_id", nullable = false)
    private Long relatedId;

    @Column(name = "content", nullable = false, length = 255)
    private String content;

    @Column(name = "is_read", nullable = false)
    @ColumnDefault("0")
    private int isRead = 0;

    @Column(name = "create_time")
    @ColumnDefault("CURRENT_TIMESTAMP")
    private java.time.Instant createTime;

    static public enum NotificationType {
        COMMENT
    }
}

