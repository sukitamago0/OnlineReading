package com.example.poject_a.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class HmacSha256Util {
    // 静态方法，生成HMAC-SHA256签名
    public static String sign(String data, String key) {
        try {
            // 获取HMAC-SHA256算法实例
            Mac mac = Mac.getInstance("HmacSHA256");
            // 用密钥初始化Mac对象
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256");
            mac.init(secretKey);
            // 对数据进行签名
            byte[] signatureBytes = mac.doFinal(data.getBytes("UTF-8"));
            // 将签名转为Base64 URL安全的字符串
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256签名生成失败", e); // 异常抛出，方便调试
        }
    }
}