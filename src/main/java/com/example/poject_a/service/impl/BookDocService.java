package com.example.poject_a.service.impl;

import com.example.poject_a.dao.BookElasticsearchRepo;
import com.example.poject_a.entity.BookDoc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class BookDocService {

    private static final Logger log = LoggerFactory.getLogger(BookDocService.class);

    @Autowired
    private BookElasticsearchRepo bookElasticsearchRepo;


//     根据书名进行模糊查询 测试用
    public List<BookDoc> searchBooks(String query) {
        return bookElasticsearchRepo.findByTitleContaining(query);
    }

    public List<Long> findBookIdsByTitle(String title) {
        log.info("Searching Elasticsearch for title: {}", title);

        // 查询 Elasticsearch
        List<BookDoc> bookDocs = bookElasticsearchRepo.findByTitleContaining(title);
        if (bookDocs == null || bookDocs.isEmpty()) {
            log.info("No books found for title: {}", title);
            return Collections.emptyList();
        }

        // 提取 ID，过滤 null
        List<Long> ids = bookDocs.stream()
                .map(BookDoc::getId)
                .filter(Objects::nonNull) // 排除 id 为 null
                .collect(Collectors.toList());

        log.info("Found {} matching IDs in Elasticsearch: {}", ids.size(), ids);
        return ids;
    }

    public void addBookToElasticsearch(BookDoc bookDoc) {
        bookElasticsearchRepo.save(bookDoc); // 插入数据
    }
}
