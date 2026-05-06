package com.example.poject_a.resp;


import com.example.poject_a.resp.DTO.CommentResp;
import lombok.Data;

import java.util.List;

@Data
public class CommentListResp {
    private List<CommentResp> comments; // 当前页的评论列表
    private long totalComments;        // 总评论数
    private int totalPages;
    private int currentPage;// 当前页数
}
