package com.example.poject_a.dao;

import com.example.poject_a.entity.Book;
import com.example.poject_a.resp.DTO.BookSearchResp;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepo extends JpaRepository<Book,Long> {

    @Query("SELECT new com.example.poject_a.resp.DTO.BookSearchResp(b.id, b.title, b.author, bt.typeName, b.publishDate, bh.viewCount, bh.likeCount, bh.collectCount, bh.commentCount) " +
            "FROM Book b " +
            "JOIN b.type bt " +
            "LEFT JOIN BookHeat bh ON b.id = bh.id " +
            "WHERE b.title LIKE CONCAT('%', :title, '%')")
    Page<BookSearchResp> findBooksWithHeatByTitle(@Param("title") String title, Pageable pageable);//无elasticsearch查询方法
    // 通过DTO自定义映射直接返回DTO   "JOIN b.type bt "默认内连接type 无type的数据不返回，left join会返回为null的数据

    // 新增方法，只用 ID 查询
    @Query("SELECT new com.example.poject_a.resp.DTO.BookSearchResp(b.id, b.title, b.author, bt.typeName, b.publishDate, bh.viewCount, bh.likeCount, bh.collectCount, bh.commentCount) " +
            "FROM Book b " +
            "JOIN b.type bt " +
            "LEFT JOIN BookHeat bh ON b.id = bh.id " +
            "WHERE b.id IN :ids")
    Page<BookSearchResp> findBooksWithHeatByIds(@Param("ids") List<Long> ids, Pageable pageable);


    Optional<Book> findById(Long bookId); // 查询书籍的基本信息

    // 使用 JPQL 查询所有指定 typeId 的书籍
    @Query("SELECT b FROM Book b WHERE b.type.id = :typeId")
    List<Book> findByTypeId(@Param("typeId") Long typeId);


    //用于定时更新 根据userid查username
    @Modifying
    @Query("UPDATE Book b SET b.author = (SELECT u.username FROM User u WHERE u.id = b.userId) WHERE b.userId IS NOT NULL")
    int updateAuthorFromUser();

    List<Book> findByUserId(Long userId);
}
