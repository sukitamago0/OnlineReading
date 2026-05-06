package com.example.poject_a.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id", nullable = false)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "author")
    private String author;

    @Lob
    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "type_id")
    private BookType type;

    @Column(name = "publish_date")
    private Instant publishDate;

    @Column(name = "content_type", length = 50)
    private String contentType;

    @Column(name = "content_path", length = 512)
    private String contentPath;

    @Lob
    @Column(name = "content")
    private String content;

    @Column(name = "shop_url")
    private String shopUrl;

    @Column(name = "img_path")
    private String image;

    // 如果BookHeat是与Book一对一的关系，可以考虑嵌套
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private BookHeat bookHeat;

    // 如果BookChapter是与Book一对多的关系，可以考虑使用集合来映射
    @OneToMany(mappedBy = "bookId", fetch = FetchType.LAZY)
    private List<BookChapter> bookChapters;

    @Column(name = "user_id")
    private Long userId;
}