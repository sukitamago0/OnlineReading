package com.example.poject_a.req;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateChapterReq {
    private Long bookId; // 书籍 ID
    private String chapterTitle; // 章节标题
    private String content; // 章节内容
    private Integer totalChapters; // 书籍总章节数（前端计算为当前章节数 + 1）
}