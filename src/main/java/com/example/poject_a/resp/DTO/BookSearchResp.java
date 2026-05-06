package com.example.poject_a.resp.DTO;

import lombok.Data;

import java.time.Instant;

@Data
public class BookSearchResp {

    private Long id;

    private String title;

    private String author;

    private String type;

    private Instant publishDate;

    private Integer viewCount;

    private Integer likeCount;

    private Integer collectCount;

    private Integer commentCount;

    public BookSearchResp(Long id, String title, String author, String type, Instant publishDate, Integer viewCount, Integer likeCount, Integer collectCount, Integer commentCount) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.type = type;
        this.publishDate = publishDate;
        this.viewCount = viewCount;
        this.likeCount = likeCount;
        this.collectCount = collectCount;
        this.commentCount = commentCount;
    }

    public BookSearchResp() {
    }
}
