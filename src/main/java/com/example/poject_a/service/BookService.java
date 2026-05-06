package com.example.poject_a.service;

import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.BookChapter;
import com.example.poject_a.resp.BookInfoDetailResp;
import com.example.poject_a.resp.BookSearchListResp;
import com.example.poject_a.resp.DTO.BookSearchResp;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BookService {

    Page<BookSearchResp>  findBooksWithHeatByTitle(String title, Pageable pageable);

    BookInfoDetailResp getBookDetails(Long bookId);

    boolean likeOrDislike(Long bookId, Long userId);

    boolean favorOrDisfavor(Long bookId, Long userId);

    boolean selectLike(Long bookId, Long userId);

    boolean selectFavor(Long bookId, Long userId);

    boolean incrementViewCount(Long bookId);


    Optional<Book> findById(Long bookId);

    List<Book> getLikedBooksByUserId(long userId);//查询某个用户点赞书籍

    BookChapter getChapterByBookIdAndChapterId(Long bookId, Long chapterId);

    BookSearchListResp getBooksByTypeId(Long typeId, int page, int size);
}
