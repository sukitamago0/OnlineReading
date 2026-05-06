package com.example.poject_a.resp;

import com.example.poject_a.resp.DTO.BookSearchResp;
import lombok.Data;

import java.util.List;

@Data
public class BookSearchListResp {
    private List<BookSearchResp> books;
    private int totalElements;
    private int totalPages;
    private int currentPage;
}
