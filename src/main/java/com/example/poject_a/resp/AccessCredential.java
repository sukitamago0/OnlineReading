package com.example.poject_a.resp;

import lombok.Data;

@Data
public class AccessCredential {
    private String signature; // HMAC签名
    private long timestamp; // 时间戳（秒）
    private String sessionKey; // 会话密钥

    public AccessCredential(String signature, long timestamp, String sessionKey) {
        this.signature = signature;
        this.timestamp = timestamp;
        this.sessionKey = sessionKey;
    }
}