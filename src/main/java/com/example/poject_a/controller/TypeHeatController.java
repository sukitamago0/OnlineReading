package com.example.poject_a.controller;

import com.example.poject_a.resp.TypeHeatRankDto;
import com.example.poject_a.service.impl.TypeHeatService;
import com.example.poject_a.utils.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 书籍类型热度排行控制器，提供类型热度排行榜查询接口。
 */
@RestController
@RequestMapping("/typeHeat")
public class TypeHeatController {

    private static final Logger LOG = LoggerFactory.getLogger(TypeHeatController.class);

    @Autowired
    private TypeHeatService typeHeatService;

    /**
     * 获取类型热度排行榜。
     * 用户可选择时间范围：ALL（全时间）、YEAR（本年）、MONTH（本月）。
     * @param periodType 时间段类型：ALL, YEAR, MONTH
     * @param periodValue 时间段值：ALL, 2025, 2025-04
     * @param page 页码，默认 0
     * @param size 每页条数，默认 10
     * @return ApiResponse 包装的排行榜数据
     */
    @GetMapping("/rank")
    public ApiResponse<Object> getHeatRank(
            @RequestParam("periodType") String periodType,
            @RequestParam("periodValue") String periodValue,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            LOG.info("获取类型热度排行: periodType={}, periodValue={}, page={}, size={}",
                    periodType, periodValue, page, size);

            // 调用 Service 获取分页数据
            Page<TypeHeatRankDto> rankPage = typeHeatService.getTypeHeatRank(periodType, periodValue, page, size);

            // 构造分页响应数据
            Map<String, Object> pageData = new HashMap<>();
            pageData.put("list", rankPage.getContent());         // 当前页数据
            pageData.put("total", rankPage.getTotalElements());  // 总记录数
            pageData.put("totalPages", rankPage.getTotalPages()); // 总页数
            pageData.put("currentPage", rankPage.getNumber());   // 当前页码

            // 返回成功响应
            return ApiResponse.success(pageData);
        } catch (IllegalArgumentException e) {
            // 参数错误，返回 400
            LOG.error("参数错误: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (RuntimeException e) {
            // 服务器内部错误，返回 400
            LOG.error("服务器错误: {}", e.getMessage());
            return ApiResponse.error("服务器错误: " + e.getMessage());
        }
    }
}