package com.example.poject_a.controller;

import com.example.poject_a.utils.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
public class AntiHotlinkController {
    private static final Logger LOG = LoggerFactory.getLogger(AntiHotlinkController.class);
    private static final String TOKEN_SECRET = "your-anti-hotlink-secret-12345";

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @GetMapping("/temp-token")
    public ApiResponse<String> getTempToken() {
        String tempToken = generateTempToken();
        redisTemplate.opsForValue().set("tempToken:" + tempToken, "valid", 30, TimeUnit.MINUTES);
        LOG.info("Generated tempToken: {}", tempToken);
        return ApiResponse.success(tempToken);
    }

    private String generateTempToken() {
        try {
            String randomValue = UUID.randomUUID().toString();
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(TOKEN_SECRET.getBytes("UTF-8"), "HmacSHA256");
            mac.init(secretKey);
            byte[] bytes = mac.doFinal(randomValue.getBytes("UTF-8"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate temp token", e);
        }
    }
}