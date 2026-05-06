package com.example.poject_a.req;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

// DTO：接收新书提交
@Getter
@Setter
public class CreateBookReq {
    private String title; // 书名
    private Long typeId; // 类型 ID
    private String description; // 简介
    private MultipartFile image; // 封面图片（可选）
}