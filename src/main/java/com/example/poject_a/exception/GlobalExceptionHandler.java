package com.example.poject_a.exception;

import com.example.poject_a.utils.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
        LOG.warn("业务异常: {}", e.getMessage());
        return new ApiResponse<>(400, e.getMessage(), null); // 默认 400
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleGenericException(Exception e) {
        LOG.error("未知错误", e);
        return new ApiResponse<>(500, "服务器内部错误", null);
    }
}