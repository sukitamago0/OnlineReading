package com.example.poject_a.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookHeatRankDTO {
    private Long bookId;          // 书籍 ID
    private String bookTitle;     // 书名
    private String author;        // 作者
    private BigDecimal heatScore; // 热度
    private Integer rankPosition; // 排名
}