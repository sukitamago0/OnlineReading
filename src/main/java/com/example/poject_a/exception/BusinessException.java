package com.example.poject_a.exception;
//自定义业务异常类
public class BusinessException extends RuntimeException{

    private BusinessExceptionCode code;

    public BusinessException(BusinessExceptionCode code) {
        super(code.getDesc());
        this.code = code;
    }

    public BusinessExceptionCode getCode() {
        return code;
    }

    public void setCode(BusinessExceptionCode code) {
        this.code = code;
    }

    //不写入堆栈
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}
