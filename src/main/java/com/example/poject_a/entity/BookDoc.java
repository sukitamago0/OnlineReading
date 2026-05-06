package com.example.poject_a.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

@Document(indexName = "books") // 指定 Elasticsearch 索引名称
@Data
public class BookDoc {

    @Id
    private Long id; // 书籍的数据库主键（id）

    private String title; // 书名
}
