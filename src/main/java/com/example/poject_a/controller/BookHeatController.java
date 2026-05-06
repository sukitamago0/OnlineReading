package com.example.poject_a.controller;

import com.example.poject_a.resp.BookHeatRankDTO;
import com.example.poject_a.service.impl.BookHeatService;
import com.example.poject_a.utils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/bookHeat")
public class BookHeatController {

    @Autowired
    private BookHeatService bookHeatService;

    @GetMapping("/rank")
    public ApiResponse<Object> getHeatRank(
            @RequestParam("periodType") String periodType,          // 时间段类型：ALL, YEAR, MONTH
            @RequestParam("periodValue") String periodValue,        // 时间段值：ALL, 2025, 2025-04
            @RequestParam(value = "page", defaultValue = "0") int page,  // 页码，默认 0
            @RequestParam(value = "size", defaultValue = "10") int size) { // 每页条数，默认 10
        try {
            // 调用 Service 获取分页数据
            Page<BookHeatRankDTO> rankPage = bookHeatService.getHeatRankPage(periodType, periodValue, page, size);

            // 构造分页响应数据
            Map<String, Object> pageData = new HashMap<>();
            pageData.put("list", rankPage.getContent());         // 当前页数据
            pageData.put("total", rankPage.getTotalElements());  // 总记录数
            pageData.put("totalPages", rankPage.getTotalPages()); // 总页数
            pageData.put("currentPage", rankPage.getNumber());   // 当前页码

            // 用 ApiResponse.success 返回成功
            return ApiResponse.success(pageData);
        } catch (IllegalArgumentException e) {
            // 参数错误，返回 400
            return ApiResponse.error(e.getMessage());
        } catch (RuntimeException e) {
            // 服务器内部错误，返回 400（或自定义状态码）
            return ApiResponse.error("服务器错误: " + e.getMessage());
        }
    }


}