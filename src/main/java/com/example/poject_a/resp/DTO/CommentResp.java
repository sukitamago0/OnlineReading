package com.example.poject_a.resp.DTO;

import com.example.poject_a.entity.BookComment;
import lombok.Data;

import java.time.Instant;

@Data
public class CommentResp {

    private Long commentId;

    private String content;

    private Long userId;

    private String userName;

    private Instant createdTime;

    private String profilePicture;

    private Integer status;

    public CommentResp(BookComment bookComment) {
        this.commentId = bookComment.getId(); // 使用 Comment 的 ID
        this.content = bookComment.getContent(); // 使用 Comment 的内容
        this.userId = bookComment.getUser().getId(); // 从 User 获取 User ID
        this.userName = bookComment.getUser().getUsername(); // 从 User 获取用户名
        this.createdTime = bookComment.getCreateTime(); // 使用 Comment 的创建时间
        this.profilePicture = bookComment.getUser().getProfilePicture(); // 从 User 获取头像
        this.status = bookComment.getStatus(); // 使用 Comment 的状态
    }

}
