package com.example.poject_a.dao;

import com.example.poject_a.entity.BookChapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookChapterRepo extends JpaRepository<BookChapter, Long> {

    List<BookChapter> findByBookId(Long bookId); // 查询书籍章节信息

    BookChapter findByBookIdAndChapterNumber(Long bookId, Integer chapterNumber);

    Optional<BookChapter> findByBookIdAndId(Long bookId, Long id);

    long countByBookId(Long bookId);
}