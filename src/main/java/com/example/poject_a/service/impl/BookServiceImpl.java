package com.example.poject_a.service.impl;

import com.example.poject_a.dao.*;
import com.example.poject_a.entity.*;
import com.example.poject_a.exception.BusinessException;
import com.example.poject_a.exception.BusinessExceptionCode;
import com.example.poject_a.resp.BookInfoDetailResp;
import com.example.poject_a.resp.BookSearchListResp;
import com.example.poject_a.resp.DTO.BookSearchResp;
import com.example.poject_a.service.BookService;
import com.example.poject_a.utils.CopyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookRepo bookRepo;

    private static final Logger LOG = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private BookDocService bookDocService; // 新增 Elasticsearch 服务

    @Autowired
    private BookChapterRepo bookChapterRepo;
    @Autowired
    private BookHeatRepo bookHeatRepo;
    @Autowired
    private BookUserLikeRepo bookUserLikeRepo;
    @Autowired
    private BookUserFavorRepo bookUserFavorRepo;
    @Autowired
    private BookTypeRepo bookTypeRepo; // 注入 BookType 数据访问对象

    /**
     * 根据 typeId 获取书籍列表，支持分页
     * @param typeId 书籍类型 ID
     * @param page 页码（从 0 开始）
     * @param size 每页大小
     * @return 分页的书籍列表 DTO
     */
    public BookSearchListResp getBooksByTypeId(Long typeId, int page, int size) {
        // 验证 typeId 是否为空或无效
        if (typeId == null || typeId < 1) {
            throw new IllegalArgumentException("Invalid typeId");
        }

        // 检查类型是否存在
        Optional<BookType> typeOptional = bookTypeRepo.findById(typeId);
        if (typeOptional.isEmpty()) {
            throw new IllegalArgumentException("Book type not found for typeId: " + typeId);
        }
        BookType bookType = typeOptional.get(); // 获取书籍类型实体，用于获取 typeName

        // 查询所有符合 typeId 的书籍
        List<Book> books = bookRepo.findByTypeId(typeId);

        // 创建分页请求对象，指定页码和每页大小
        PageRequest pageRequest = PageRequest.of(page, size);

        // 计算分页的起始和结束索引
        int start = (int) pageRequest.getOffset();
        int end = Math.min((start + pageRequest.getPageSize()), books.size());

        // 获取分页后的书籍子集
        List<Book> pagedBooks = books.subList(start, end);

        // 使用 CopyUtil 将 Book 转换为 BookSearchResp
        List<BookSearchResp> bookSearchResps = CopyUtil.copyList(pagedBooks, BookSearchResp.class);

        // 手动设置 BookSearchResp 中的额外字段（CopyUtil 无法自动处理的关系字段）
        for (int i = 0; i < bookSearchResps.size(); i++) {
            Book book = pagedBooks.get(i); // 获取对应的 Book 实体
            BookSearchResp resp = bookSearchResps.get(i); // 获取对应的 DTO

            // 设置 type 字段，从 BookType 中获取 typeName
            resp.setType(bookType.getTypeName());

            // 设置热度数据，从 BookHeat 中获取（处理空值情况）
            resp.setViewCount(book.getBookHeat() != null ? book.getBookHeat().getViewCount() : 0);
            resp.setLikeCount(book.getBookHeat() != null ? book.getBookHeat().getLikeCount() : 0);
            resp.setCollectCount(book.getBookHeat() != null ? book.getBookHeat().getCollectCount() : 0);
            resp.setCommentCount(book.getBookHeat() != null ? book.getBookHeat().getCommentCount() : 0);
        }

        // 创建分页对象，用于计算总数和总页数
        Page<Book> bookPage = new PageImpl<>(pagedBooks, pageRequest, books.size());

        // 构造返回 DTO
        BookSearchListResp response = new BookSearchListResp();
        response.setBooks(bookSearchResps); // 设置书籍列表
        response.setTotalElements((int) bookPage.getTotalElements()); // 设置总记录数
        response.setTotalPages(bookPage.getTotalPages()); // 设置总页数
        response.setCurrentPage(page); // 设置当前页码

        return response; // 返回分页结果
    }


//    elasticsearch引入后查询
    @Override
    public Page<BookSearchResp> findBooksWithHeatByTitle(String title, Pageable pageable) {
        try {
            // 1. 从 Elasticsearch 获取匹配的 ID 列表
            List<Long> bookIds = bookDocService.findBookIdsByTitle(title);
            if (bookIds.isEmpty()) {
                LOG.info("No books found in Elasticsearch for title: {}", title);
                return new PageImpl<>(List.of(), pageable, 0); // 返回空分页
            }

            // 2. 用 ID 列表从数据库查询完整信息
            Page<BookSearchResp> bookPage = bookRepo.findBooksWithHeatByIds(bookIds, pageable);
            LOG.info("Found {} books in database for IDs: {}", bookPage.getTotalElements(), bookIds);

            return bookPage;
        } catch (Exception e) {
            LOG.error("Error finding books with title: {}", title, e);
            throw new RuntimeException("Error finding books with title: " + title, e);
        }
    }


    @Override
    public BookInfoDetailResp getBookDetails(Long bookId) {
        Optional<Book> bookOptional = bookRepo.findById(bookId);
        if (!bookOptional.isPresent()) {
            throw new RuntimeException("Book not found with id: " + bookId);
        }
        Book book = bookOptional.get();

        // 查询书籍热度信息
        Optional<BookHeat> bookHeatOptional = bookHeatRepo.findById(bookId);
        BookHeat bookHeat = bookHeatOptional.orElse(new BookHeat()); // 若没有热度信息，则创建空对象

        // 查询书籍章节信息
        List<BookChapter> chapters = bookChapterRepo.findByBookId(bookId);

        // 封装返回的书籍详情数据
        BookInfoDetailResp response = new BookInfoDetailResp();
        response.setBook(book);
        response.setBookHeat(bookHeat);
        response.setBookChapter(chapters);

        return response;
    }

    @Override
    @Transactional
    public boolean likeOrDislike(Long bookId, Long userId) {
        Optional<BookUserLike> likeRecord = bookUserLikeRepo.findByBookIdAndUserId(bookId, userId);
        if (likeRecord.isPresent()) {
            BookUserLike existingLike = likeRecord.get();
            boolean currentStatus = existingLike.getLikeStatus();

            if (currentStatus) {
                // 如果当前是点赞，取消点赞（设置为false）
                existingLike.setLikeStatus(false);
                bookUserLikeRepo.save(existingLike);  // 更新状态

                // 更新书籍的点赞量
                bookHeatRepo.updateLikeCount(bookId, -1);  // 点赞量减1
            } else {
                // 如果当前是取消点赞，重新点赞（设置为true）
                existingLike.setLikeStatus(true);
                bookUserLikeRepo.save(existingLike);  // 更新状态

                // 更新书籍的点赞量
                bookHeatRepo.updateLikeCount(bookId, 1);  // 点赞量加1
            }
        }else{
            BookUserLike newLike = new BookUserLike();
            Book book = new Book();
            book.setId(bookId);
            User user = new User();
            user.setId(userId);

            newLike.setBook(book);
            newLike.setUser(user);
            newLike.setLikeStatus(true);
            newLike.setCreateTime(Instant.now());

            bookUserLikeRepo.save(newLike);  // 插入新记录

            // 更新书籍的点赞量
            bookHeatRepo.updateLikeCount(bookId, 1);  // 点赞量加1
        }

        return true;
    }

    @Override
    @Transactional
    public boolean favorOrDisfavor(Long bookId, Long userId) {
        Optional<BookUserFavorites> likeRecord = bookUserFavorRepo.findByBookIdAndUserId(bookId,userId);
        if (likeRecord.isPresent()) {
            BookUserFavorites existingLike = likeRecord.get();
            boolean currentStatus = existingLike.getFavoriteStatus();

            if (currentStatus) {
                // 如果当前已经收藏，取消收藏（设置为false）
                existingLike.setFavoriteStatus(false);
                bookUserFavorRepo.save(existingLike);  // 更新状态


                bookHeatRepo.updateFavorCount(bookId, -1);  // 收藏量减1
            } else {

                existingLike.setFavoriteStatus(true);
                bookUserFavorRepo.save(existingLike);  // 更新状态

                // 更新书籍的点赞量
                bookHeatRepo.updateFavorCount(bookId, 1);  // 点赞量加1
            }
        }else{
            BookUserFavorites newFavor = new BookUserFavorites();
            Book book = new Book();
            book.setId(bookId);
            User user = new User();
            user.setId(userId);

            newFavor.setBook(book);
            newFavor.setUser(user);
            newFavor.setFavoriteStatus(true);
            newFavor.setCreateTime(Instant.now());

            bookUserFavorRepo.save(newFavor);  // 插入新记录

            // 更新书籍的点赞量
            bookHeatRepo.updateFavorCount(bookId, 1);  // 点赞量加1
        }
        return true;
    }

    @Override
    public boolean selectLike(Long bookId, Long userId) {
        Optional<BookUserLike> likeRecord = bookUserLikeRepo.findByBookIdAndUserId(bookId, userId);
        if (likeRecord.isPresent()) {
            BookUserLike existingLike = likeRecord.get();
            boolean currentStatus = existingLike.getLikeStatus();
            return currentStatus;
        }else{
            return false;
        }
    }

    @Override
    public boolean selectFavor(Long bookId, Long userId){
        Optional<BookUserFavorites> favorRecord = bookUserFavorRepo.findByBookIdAndUserId(bookId, userId);
        if (favorRecord.isPresent()) {
            BookUserFavorites existingLike = favorRecord.get();
            boolean currentStatus = existingLike.getFavoriteStatus();
            return currentStatus;
        }else{
            return false;
        }
    }

    @Override
    public boolean incrementViewCount(Long bookId) {
        // 检查书籍是否存在
        Optional<Book> book = bookRepo.findById(bookId);
        if (!book.isPresent()) {
            LOG.info("不应该发生的错误：incrementViewCount: Book with id {} not found", bookId);
            return false; // 如果书籍不存在，直接返回 false
        }

        // 获取或初始化书籍热度数据
        Optional<BookHeat> bookHeat = bookHeatRepo.findById(bookId);
        if (bookHeat.isPresent()) {
            BookHeat bookHeat_existing = bookHeat.get();
            bookHeat_existing.setViewCount(bookHeat_existing.getViewCount() + 1);
            bookHeatRepo.save(bookHeat_existing);
            return true;
        } else {
            // 如果没有找到热度数据，则创建新的 BookHeat 对象
            BookHeat newBookHeat = new BookHeat();
            newBookHeat.setId(bookId);
            newBookHeat.setViewCount(1); // 初始值为 1
            bookHeatRepo.save(newBookHeat);
            return true; // 返回 true，表示操作成功
        }
    }

    @Override
    public Optional<Book> findById(Long bookId) {
        return bookRepo.findById(bookId);
    }


    //查找某用户点赞的书籍
    @Override
    public List<Book> getLikedBooksByUserId(long userId) {
        try {
            List<Book> likedBooks = bookUserLikeRepo.findLikedBooksByUserId(userId);
            return likedBooks != null ? likedBooks : List.of();
        } catch (DataAccessException e) {
            LOG.info("Failed to fetch liked books for userId: {}, error: {}", userId, e.getMessage(), e);
            return null;
        }
    }

    @Override
    public BookChapter getChapterByBookIdAndChapterId(Long bookId, Long chapterId) throws BusinessException {
        LOG.info("查询章节: bookId={}, chapterId={}", bookId, chapterId);

        Optional<BookChapter> chapterOptional = bookChapterRepo.findByBookIdAndId(bookId, chapterId);
        if (chapterOptional.isEmpty()) {
            LOG.warn("章节不存在: bookId={}, chapterId={}", bookId, chapterId);
            throw new BusinessException(BusinessExceptionCode.CHAPTER_NOT_FOUND);
        }

        return chapterOptional.get();
    }

}
