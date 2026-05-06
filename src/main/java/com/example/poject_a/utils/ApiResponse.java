package com.example.poject_a.utils;

//封装接口类 用于返回统一数据格式给前端
public class ApiResponse<T> {
    private int status;
    private String message;
    private T data;

    // 构造函数、getter、setter

    public ApiResponse(int status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    //成功时调用的返回api
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, "Success", data);
    }

    //失败是调用的返回api
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(400, message, null);
    }

    //401 token error
    public static <T> ApiResponse<T> authError(String message) {
        return new ApiResponse<>(401, message, null);
    }
    // getter和setter方法...

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
