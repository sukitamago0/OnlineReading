package com.example.poject_a.service.impl;

import com.example.poject_a.dao.BookChapterRepo;
import com.example.poject_a.dao.BookRepo;
import com.example.poject_a.dao.BookTypeRepo;
import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.BookChapter;
import com.example.poject_a.entity.BookType;
import com.example.poject_a.req.CreateBookReq;
import com.example.poject_a.req.CreateChapterReq;
import com.example.poject_a.resp.SubmitBookResp;
import com.example.poject_a.resp.TypeResp;
import com.example.poject_a.utils.CopyUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookSubmitService {

    @Autowired
    private BookRepo bookRepository;

    @Autowired
    private BookChapterRepo chapterRepository;

    @Autowired
    private BookTypeRepo bookTypeRepository;

    public List<SubmitBookResp> getBooksByUserId(Long userId) {
        // 校验用户 ID
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        try {
            // 查询用户的所有书籍
            List<Book> books = bookRepository.findByUserId(userId);
            // 修改：手动转换并添加 totalChapters
            return books.stream().map(book -> {
                SubmitBookResp resp = CopyUtil.copy(book, SubmitBookResp.class);
                // 设置 totalChapters，通过查询 BookChapter 数量
                long chapterCount = chapterRepository.countByBookId(book.getId());
                resp.setTotalChapters((int) chapterCount);
                resp.setBookId(book.getId());
                return resp;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("查询书籍失败: " + e.getMessage());
        }
    }

    @Transactional
    public void createChapter(CreateChapterReq req) {
        // 校验参数
        if (req.getBookId() == null) {
            throw new IllegalArgumentException("书籍ID不能为空");
        }
        if (req.getChapterTitle() == null || req.getChapterTitle().isBlank()) {
            throw new IllegalArgumentException("章节标题不能为空");
        }
        if (req.getContent() == null || req.getContent().isBlank()) {
            throw new IllegalArgumentException("章节内容不能为空");
        }
        if (req.getTotalChapters() == null || req.getTotalChapters() <= 0) {
            throw new IllegalArgumentException("章节总数必须大于0");
        }

        try {
            // 从 SecurityContextHolder 获取 userId
            String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId;
            try {
                userId = Long.valueOf(userIdStr);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("无效的用户ID");
            }

            // 验证书籍存在
            Book book = bookRepository.findById(req.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("书籍不存在"));

            // 验证 totalChapters 是否正确
            long currentCount = chapterRepository.countByBookId(req.getBookId());
            if (req.getTotalChapters() != currentCount + 1) {
                throw new IllegalArgumentException("章节总数不正确，应为当前章节数加1");
            }

            // 验证用户权限（确保书籍属于该用户）
            if (!book.getUserId().equals(userId)) {
                throw new IllegalArgumentException("无权操作此书籍");
            }

            // 创建新章节
            BookChapter chapter = new BookChapter();
            chapter.setBookId(req.getBookId());
            chapter.setChapterTitle(req.getChapterTitle());
            chapter.setContent(req.getContent());
            chapter.setChapterNumber(req.getTotalChapters());
            chapter.setCreateTime(Instant.now());
            chapter.setLastUpdated(Instant.now());
            chapter.setPublished(0); // 默认未发布
            chapter.setUserid(userId);
            // contentPath 留空（若需上传文件，需另设逻辑）
            chapter.setContentPath(null);

            // 保存章节
            chapterRepository.save(chapter);
        } catch (IllegalArgumentException e) {
            throw e; // 直接抛出校验异常
        } catch (Exception e) {
            throw new RuntimeException("创建章节失败: " + e.getMessage());
        }
    }

    // 新增：查询所有类型
    public List<TypeResp> getAllTypes() {
        try {
            return bookTypeRepository.findAll().stream().map(type -> {
                TypeResp resp = new TypeResp();
                resp.setId(type.getId());
                resp.setTypeName(type.getTypeName());
                return resp;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("查询类型失败: " + e.getMessage());
        }
    }

    // 新增：创建新书
    @Transactional
    public void createBook(CreateBookReq req) {
        // 校验
        if (req.getTitle() == null || req.getTitle().isBlank()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        if (req.getTypeId() == null) {
            throw new IllegalArgumentException("类型不能为空");
        }

        try {
            // 获取 userId
            String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = Long.valueOf(userIdStr);

            // 验证类型
            BookType type = bookTypeRepository.findById(req.getTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("类型不存在"));

            // 处理图片
            String imagePath = null;
            if (req.getImage() != null && !req.getImage().isEmpty()) {
                try {
                    String uploadDir = "uploads/books/";
                    File dir = new File(uploadDir);
                    if (!dir.exists()) {
                        dir.mkdirs();
                    }
                    String fileName = UUID.randomUUID() + "_" + req.getImage().getOriginalFilename();
                    File file = new File(uploadDir + fileName);
                    req.getImage().transferTo(file);
                    imagePath = uploadDir + fileName;
                } catch (IOException e) {
                    throw new RuntimeException("图片上传失败: " + e.getMessage());
                }
            }

            // 创建 Book
            Book book = new Book();
            book.setTitle(req.getTitle());
            book.setDescription(req.getDescription());
            book.setType(type);
            book.setUserId(userId);
            book.setImage(imagePath);
            book.setPublishDate(Instant.now());
            // 其他字段设为 null
            book.setAuthor(null);
            book.setContent(null);
            book.setContentPath(null);
            book.setContentType(null);
            book.setShopUrl(null);

            // 保存
            bookRepository.save(book);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("创建书籍失败: " + e.getMessage());
        }
    }
}