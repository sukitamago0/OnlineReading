package com.example.poject_a.controller;

import com.example.poject_a.entity.BookChapter;
import com.example.poject_a.exception.BusinessException;
import com.example.poject_a.exception.BusinessExceptionCode;
import com.example.poject_a.req.BookSearchReq;
import com.example.poject_a.resp.BookInfoDetailResp;
import com.example.poject_a.resp.BookSearchListResp;
import com.example.poject_a.resp.DTO.BookSearchResp;
import com.example.poject_a.service.BookNPLService;
import com.example.poject_a.service.BookService;
import com.example.poject_a.utils.ApiResponse;
import com.example.poject_a.utils.Constant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/books")
public class BookController {
    @Autowired
    private BookService bookService;

    @Autowired
    BookNPLService bookNPLService;

    private static final Logger LOG = LoggerFactory.getLogger(BookController.class);

    @PostMapping("/searchByTitle")//*****具体逻辑可以迁移至service
    public ApiResponse<BookSearchListResp> searchByTitle(@RequestBody BookSearchReq req) {

        try{
            String query = req.getQuery();
            int page = req.getPage();
            int size = Constant.PerPageSize;//固定每页20条

            Pageable pageable = PageRequest.of(page - 1, size);//pageable从0开始
            Page<BookSearchResp> bookPage = bookService.findBooksWithHeatByTitle(query, pageable);


            BookSearchListResp resp = new BookSearchListResp();
            resp.setBooks(bookPage.getContent());
            resp.setTotalElements(bookPage.getNumberOfElements());//总查询结果个数
            resp.setTotalPages(bookPage.getTotalPages());//总页数
            resp.setCurrentPage(bookPage.getNumber() + 1);

            return ApiResponse.success(resp);
        }catch (Exception e){
            return ApiResponse.error("查询失败");}
    }

    @GetMapping("/book/{bookId}")
    public ApiResponse<BookInfoDetailResp> getBookDetail(@PathVariable Long bookId) {
        BookInfoDetailResp bookDetails;
        try {
            bookDetails = bookService.getBookDetails(bookId);
        } catch (Exception e) {
            return ApiResponse.error("book not found");
        }
        return ApiResponse.success(bookDetails);
    }

    @GetMapping("/likeOrDislike")
    public ApiResponse<Boolean> likeOrDislike(@RequestParam Long bookId, @RequestParam Long userId) {
        boolean flag = false;
        try {
            flag = bookService.likeOrDislike(bookId,userId);
            if(!flag){
                return ApiResponse.error("ERROR1:/like-status/{bookId}");
            }
        }catch(Exception e){
            return  ApiResponse.error("ERROR2:/like-status/{bookId}");
        }
        return ApiResponse.success(flag);
    }

    @GetMapping("/favorOrDisfavor")
    public ApiResponse<Boolean> favorOrDisfavor(@RequestParam Long bookId, @RequestParam Long userId) {
        boolean flag = false;
        try {
            flag = bookService.favorOrDisfavor(bookId,userId);
            if(!flag){
                return ApiResponse.error("ERROR1:/like-status/{bookId}");
            }
        }catch(Exception e){
            return  ApiResponse.error("ERROR2:/like-status/{bookId}");
        }
        return ApiResponse.success(flag);
    }

    @GetMapping("/selectlikeStatues")
    public ApiResponse<Boolean> seleclikeStatues(@RequestParam Long bookId, @RequestParam Long userId) {//查找点赞和收藏
        boolean isLike = false;
        try {
            isLike = bookService.selectLike(bookId, userId);
            return ApiResponse.success(isLike);
        } catch (Exception e) {
            return ApiResponse.error("ERROR:/selectLike/{bookId}");
        }
    }

    @GetMapping("/selectfavorStatues")
    public ApiResponse<Boolean> selectfavorStatues(@RequestParam Long bookId, @RequestParam Long userId) {//查找点赞和收藏
        boolean isFavor = false;
        try {
            isFavor = bookService.selectFavor(bookId, userId);
            return ApiResponse.success(isFavor);
        } catch (Exception e) {
            return ApiResponse.error("ERROR:/selectFavor/{bookId}");
        }
    }

    @PostMapping("/book/incrementViewCount_{bookId}")
    public ApiResponse<String> incrementViewCount(@PathVariable("bookId") Long bookId) {
        boolean result = bookService.incrementViewCount(bookId);

        if (result) {
            // 操作成功，返回 200 状态码
            return ApiResponse.success("Success to increment view count");
        } else {
            // 操作失败，返回 400 状态码，表示书籍或热度数据不存在
            return ApiResponse.error("fail to increment:unexpected error");
        }
    }

//    @GetMapping("/book/testing")
//    public ApiResponse getCommentsByBookId() {
//
//        System.out.println("testing");
//        // 返回统一的封装接口
//        return ApiResponse.success("testing");
//    }

    @GetMapping("/summary/{bookId}")
    public ApiResponse<String> summary(@PathVariable("bookId") Long bookId) {
        String s = bookNPLService.generateSummary(bookId);
        return ApiResponse.success(s);
    }

    @GetMapping("/Reading/{bookId}-{chapterId}")//规范接口 2025.4.1
    public ApiResponse<BookChapter> reading(@PathVariable("bookId") Long bookId,
                                            @PathVariable("chapterId") Long chapterId) {
        try {
            // 参数校验
            if (bookId == null || chapterId == null) {
                LOG.warn("参数无效: bookId={}, chapterId={}", bookId, chapterId);
                return ApiResponse.error("书籍ID或章节ID不能为空");
            }

            BookChapter chapter = bookService.getChapterByBookIdAndChapterId(bookId, chapterId);
            return ApiResponse.success(chapter);
        } catch (BusinessException e) {
            LOG.warn("业务异常: bookId={}, chapterId={}, error={}", bookId, chapterId, e.getMessage());
            if (e.getCode() == BusinessExceptionCode.CHAPTER_NOT_FOUND) {
                return new ApiResponse<>(404, e.getMessage(), null);
            }
            return new ApiResponse<>(400, e.getMessage(), null); // 默认 400
        } catch (Exception e) {
            LOG.error("服务器错误: bookId={}, chapterId={}", bookId, chapterId, e);
            return new ApiResponse<>(500, "服务器内部错误，请稍后再试", null);
        }
    }


    /**
     * 获取指定类型的所有书籍
     * @param typeId 书籍类型 ID
     * @param page 页码，默认为 0
     * @param size 每页大小，默认为 10
     * @return ApiResponse 包含分页书籍列表
     */
    @GetMapping("/typeshow")
    public ApiResponse<BookSearchListResp> getBooksByType(
            @RequestParam("typeId") Long typeId, // 从查询参数中获取 typeId
            @RequestParam(value = "page", defaultValue = "0") int page, // 页码，默认 0
            @RequestParam(value = "size", defaultValue = "20") int size) { // 每页大小，默认 20
        try {
            // 调用服务层获取分页书籍列表
            BookSearchListResp books = bookService.getBooksByTypeId(typeId, page, size);

            // 返回成功的 ApiResponse
            return ApiResponse.success(books);
        } catch (IllegalArgumentException e) {
            // 处理参数错误，返回 400 状态码
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            // 处理其他异常，返回 400 状态码
            return ApiResponse.error("Failed to fetch books: " + e.getMessage());
        }
    }

}
