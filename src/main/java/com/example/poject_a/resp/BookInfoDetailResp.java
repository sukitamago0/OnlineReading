package com.example.poject_a.resp;

import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.BookChapter;
import com.example.poject_a.entity.BookHeat;
import lombok.Data;

import java.util.List;

@Data
public class BookInfoDetailResp {

    private Book book;
    private BookHeat bookHeat;
    private List<BookChapter> bookChapter;

}
