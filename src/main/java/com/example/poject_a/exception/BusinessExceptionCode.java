package com.example.poject_a.exception;

public enum BusinessExceptionCode {
    USER_LOGIN_NAME_EXIST("登录名已存在"),
    LOGIN_USER_ERROR("该账号不存在"),
    PSW_ERROR("密码错误"),
    CHAPTER_NOT_FOUND("章节不存在"), // 新增
    UNPREDICTABLE_ERROR("不可预计的错误");

    private String desc;

    BusinessExceptionCode(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}