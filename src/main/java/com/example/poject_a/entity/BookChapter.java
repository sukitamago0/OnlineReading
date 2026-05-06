package com.example.poject_a.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "book_chapters")
public class BookChapter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chapter_id", nullable = false)
    private Long id;

    @Column(name = "chapter_number", nullable = false)
    private Integer chapterNumber;

    @Column(name = "chapter_title", nullable = false)
    private String chapterTitle;

    @Lob
    @Column(name = "content")
    private String content;

    @Column(name = "content_path", length = 512)
    private String contentPath;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "create_time")
    private Instant createTime;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "last_updated")
    private Instant lastUpdated;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "published")
    private int published;

    @Column(name = "user_id")
    private Long userid;

}