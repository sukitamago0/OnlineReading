package com.example.poject_a.dao;

import com.example.poject_a.entity.BookUserFavorites;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookUserFavorRepo extends JpaRepository<BookUserFavorites,Long> {

    Optional<BookUserFavorites> findByBookIdAndUserId(Long bookId, Long userId);
}

