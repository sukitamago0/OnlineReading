package com.example.poject_a.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = generateSecretKey();
    // Access Token 的过期时间，1小时
    public static final long ACCESS_TOKEN_EXPIRATION = 60 * 60  * 1000;
    // Refresh Token 的过期时间，30天
    public static final long REFRESH_TOKEN_EXPIRATION = 60 * 60 * 1000 * 24 * 7;

    // 生成一个密钥
    private static String generateSecretKey() {
        SecureRandom secureRandom = new SecureRandom();  // 使用安全的随机数生成器
        byte[] keyBytes = new byte[32];  // 生成32字节长度的密钥（256位）
        secureRandom.nextBytes(keyBytes);  // 填充字节数组
        return Base64.getEncoder().encodeToString(keyBytes);  // 使用 Base64 编码
    }


    // 生成 JWT
    public static String generateToken(String username, long expirationTime) {
        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
        return JWT.create()
                .withSubject(username)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + expirationTime))
                .sign(algorithm);
    }

    // 验证 JWT
    public static DecodedJWT verifyToken(String token) {
        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
        return JWT.require(algorithm)
                .build()
                .verify(token);
    }

    // 判断 JWT 是否过期
    public static boolean isTokenExpired(String token) {
        DecodedJWT decodedJWT = verifyToken(token);
        return decodedJWT.getExpiresAt().before(new Date());
    }

    // 修改为正确提取用户 ID（假设用户名就是用户 ID）
    public String getUserIdFromToken(String token) {
        return verifyToken(token).getSubject();
    }
}