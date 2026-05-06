package com.example.poject_a.dao;

import com.example.poject_a.entity.BookComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookCommentRepo extends JpaRepository<BookComment, Long> {

    @Query("SELECT bc FROM BookComment bc "
            + "JOIN FETCH bc.user u "
            + "JOIN FETCH bc.book b "
            + "WHERE bc.book.id = :bookId")
    Page<BookComment> findCommentsByBookIdWithUserAndBook(@Param("bookId") Long bookId, Pageable pageable);
    //全查询避免懒加载问题
}
