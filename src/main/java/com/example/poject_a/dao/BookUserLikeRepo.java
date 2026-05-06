package com.example.poject_a.dao;

import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.BookUserLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookUserLikeRepo extends JpaRepository<BookUserLike,Long> {

    Optional<BookUserLike> findByBookIdAndUserId(Long bookId, Long userId);

    @Query("SELECT bl.book FROM BookUserLike bl WHERE bl.user.id = :userId AND bl.likeStatus = TRUE")
    List<Book> findLikedBooksByUserId(@Param("userId") Long userId);
}