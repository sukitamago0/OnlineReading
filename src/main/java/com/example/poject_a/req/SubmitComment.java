package com.example.poject_a.req;

import lombok.Data;

@Data
public class SubmitComment {
    private long bookId;
    private long userId;
    private String content;
}
