package com.example.poject_a.utils;

import java.io.Serializable;

public class RequestContent implements Serializable {

    private static ThreadLocal<String> remoteAddr = new ThreadLocal<>();

    //获取ip
    public static String getRemoteAddr(){
        return remoteAddr.get();
    }

    //存储远程ip字符串
    public static void setRemoteAddr(String remoteAddr){
        RequestContent.remoteAddr.set(remoteAddr);
    }
}
