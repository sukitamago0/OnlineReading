package com.example.poject_a.resp;

import lombok.Data;

@Data
public class SubmitBookResp {
    private Long bookId;
    private String title;
    private String description;
    private String imgPath;
    private Integer totalChapters;
}