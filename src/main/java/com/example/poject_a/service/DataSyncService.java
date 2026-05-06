package com.example.poject_a.service;

import com.example.poject_a.dao.BookElasticsearchRepo;
import com.example.poject_a.dao.BookRepo;
import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.BookDoc;
import com.example.poject_a.utils.CopyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class DataSyncService {
    private static final Logger log = LoggerFactory.getLogger(DataSyncService.class);

    @Autowired
    private BookRepo bookRepo;

    @Autowired
    private BookElasticsearchRepo esRepo;

    // 一次性导入所有书籍（全量同步，先删除旧数据）
    public void syncAllBooksToElasticsearch() {
        log.info("Starting full sync to Elasticsearch...");

        // 删除 Elasticsearch 中的旧数据
        log.info("Deleting existing data in Elasticsearch...");
        esRepo.deleteAll();

        // 从数据库查询所有书籍
        List<Book> books = bookRepo.findAll();
        log.info("Found {} books in database", books.size());

        // 使用 CopyUtil 转换列表
        List<BookDoc> bookDocs = CopyUtil.copyList(books, BookDoc.class);

        // 批量保存到 Elasticsearch
        esRepo.saveAll(bookDocs);
        log.info("Synced {} books", bookDocs.size());

        log.info("Full sync completed");
    }

    // 定时任务，每小时同步一次
    @Scheduled(cron = "${heat.rank.update-cron}")
    public void scheduledSyncBooksToElasticsearch() {
        log.info("Starting scheduled sync to Elasticsearch...");
        try {
            syncAllBooksToElasticsearch(); // 复用全量同步方法
        } catch (Exception e) {
            log.error("Scheduled sync failed: {}", e.getMessage(), e);
        }
        log.info("Scheduled sync completed");
    }
}