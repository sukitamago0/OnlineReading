package com.example.poject_a.dao;

import com.example.poject_a.entity.BookHeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookHeatRepo extends JpaRepository<BookHeat, Long> {

    Optional<BookHeat> findById(Long id); // 查询书籍热度信息

    @Modifying
    @Query("UPDATE BookHeat bh SET bh.likeCount = bh.likeCount + :change WHERE bh.id = :bookId")
    void updateLikeCount(@Param("bookId") Long bookId, @Param("change") int change);

    @Modifying
    @Query("UPDATE BookHeat bh SET bh.collectCount = bh.collectCount + :change WHERE bh.id = :bookId")
    void updateFavorCount(@Param("bookId") Long bookId, @Param("change") int change);

}