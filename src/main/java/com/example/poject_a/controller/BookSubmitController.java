package com.example.poject_a.controller;

import com.example.poject_a.req.CreateBookReq;
import com.example.poject_a.req.CreateChapterReq;
import com.example.poject_a.resp.SubmitBookResp;
import com.example.poject_a.resp.TypeResp;
import com.example.poject_a.service.impl.BookSubmitService;
import com.example.poject_a.utils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/booksubmit")
public class BookSubmitController {

    @Autowired
    private BookSubmitService bookSubmitService;

    @GetMapping("/by-author")
    public ApiResponse<List<SubmitBookResp>> getBooksByAuthor(@RequestParam("userId") Long userId) {
        try {
            List<SubmitBookResp> books = bookSubmitService.getBooksByUserId(userId);
            return ApiResponse.success(books);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("服务器错误，请稍后重试");
        }
    }

    // 提交新章节
    @PostMapping("/chapters")
    public ApiResponse<Void> createChapter(@RequestBody CreateChapterReq req) {
        try {
            bookSubmitService.createChapter(req);
            return ApiResponse.success(null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("服务器错误，请稍后重试");
        }
    }

    // 新增：查询所有类型
    @GetMapping("/types")
    public ApiResponse<List<TypeResp>> getAllTypes() {
        try {
            List<TypeResp> types = bookSubmitService.getAllTypes();
            return ApiResponse.success(types);
        } catch (Exception e) {
            return ApiResponse.error("服务器错误，请稍后重试");
        }
    }

    // 新增：提交新书

    // 修改：匹配前端 FormData 键名
    @PostMapping(value = "/new", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Void> createBook(
            @RequestParam("title") String title,
            @RequestParam("typeId") Long typeId,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        try {
            CreateBookReq req = new CreateBookReq();
            req.setTitle(title);
            req.setTypeId(typeId);
            req.setDescription(description);
            req.setImage(image);
            bookSubmitService.createBook(req);
            return ApiResponse.success(null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("服务器错误，请稍后重试");
        }
    }
}