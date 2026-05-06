package com.example.poject_a.controller;

import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.BookComment;
import com.example.poject_a.entity.User;
import com.example.poject_a.req.SubmitComment;
import com.example.poject_a.resp.CommentListResp;
import com.example.poject_a.resp.DTO.CommentResp;
import com.example.poject_a.service.impl.BookCommentServiceImpl;
import com.example.poject_a.service.impl.BookServiceImpl;
import com.example.poject_a.service.impl.UserServiceImpl;
import com.example.poject_a.utils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/comments")
public class BookCommentController {

    @Autowired
    private BookCommentServiceImpl bookCommentService;

    @Autowired
    private BookServiceImpl bookService;

    @Autowired
    private UserServiceImpl userService;

    // 获取指定书籍的评论
    @GetMapping("/book/{bookId}")
    public ApiResponse<CommentListResp> getCommentsByBookId(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0") int page) {

        int size = 10; // 每页大小

        // 创建 Pageable 对象，支持排序和分页
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createTime"))); // 按创建时间降序排列

        // 调用 Service 层获取评论数据
        Page<CommentResp> commentPage = bookCommentService.getCommentsByBookId(bookId, pageable);

        // 将评论数据和分页信息封装成 CommentListResp
        CommentListResp commentListResp = new CommentListResp();
        commentListResp.setComments(commentPage.getContent()); // 当前页的评论列表
        commentListResp.setTotalComments(commentPage.getTotalElements()); // 总评论数
        commentListResp.setTotalPages(commentPage.getTotalPages()); // 总页数
        commentListResp.setCurrentPage(commentPage.getPageable().getPageNumber()); // 当前页

        // 返回统一的封装接口
        return ApiResponse.success(commentListResp);
    }

    @PostMapping("/postcomment")
    public ApiResponse<String> postComment(@RequestBody SubmitComment commentReq) {
        // 1. 获取请求参数
        Long userId = Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
        Long bookId = commentReq.getBookId();
        String content = commentReq.getContent();

        // 2. 创建评论对象
        BookComment newComment = new BookComment();

        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Book book = bookService.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        newComment.setUser(user); // 设置评论者
        newComment.setBook(book); // 设置评论的书籍
        newComment.setContent(content);
        newComment.setCreateTime(Instant.now()); // 使用当前时间
        newComment.setStatus(1); // 状态设为1表示评论有效

        // 3. 保存评论
        bookCommentService.addComment(newComment);

        // 5. 返回响应
        return ApiResponse.success("Comment submitted successfully");
    }

}