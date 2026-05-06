package com.example.poject_a.dao;

import com.example.poject_a.entity.BookType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookTypeRepo extends JpaRepository<BookType, Long> {
}
