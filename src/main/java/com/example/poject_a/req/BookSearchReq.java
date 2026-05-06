package com.example.poject_a.req;

import lombok.Data;

@Data
public class BookSearchReq {
    private String query;//查询内容
    private int page;//当前页号
}
