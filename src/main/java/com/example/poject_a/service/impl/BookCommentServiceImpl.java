package com.example.poject_a.service.impl;

import com.example.poject_a.dao.BookCommentRepo;
import com.example.poject_a.dao.BookRepo;
import com.example.poject_a.entity.BookComment;
import com.example.poject_a.resp.DTO.CommentResp;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class BookCommentServiceImpl {

    @Autowired
    private BookCommentRepo bookCommentRepo;

    private static final Logger LOG = LoggerFactory.getLogger(BookCommentServiceImpl.class);

    @Autowired
    private BookRepo bookRepo;

    // 新增：注入 NotificationService
    @Autowired
    private NotificationService notificationService;


    public Page<CommentResp> getCommentsByBookId(Long bookId, Pageable pageable) {
        // 根据 bookId 查找评论，返回的是 BookComment 实体
        Page<BookComment> page = bookCommentRepo.findCommentsByBookIdWithUserAndBook(bookId, pageable);

        // 将查询结果中的 BookComment 转换成 CommentResp 返回page<bookcomment>对象
        return page.map(bookComment -> new CommentResp(bookComment));
    }


    /**
     * 添加评论并通知作者
     * @param newComment 要添加的评论
     */
    @Transactional
    public void addComment(BookComment newComment) {
        // 保存评论
        BookComment savedComment = bookCommentRepo.save(newComment);

        // 触发通知websocket
        Long bookId = savedComment.getBook().getId();
        Long commenterId = savedComment.getUser().getId();
        String content = savedComment.getContent();
        Long commentId = savedComment.getId();
        notificationService.sendCommentNotification(bookId, commenterId, content, commentId);
    }


    public void save(BookComment newComment) {
        bookCommentRepo.save(newComment);
    }

}