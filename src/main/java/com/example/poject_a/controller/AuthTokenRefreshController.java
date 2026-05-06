package com.example.poject_a.controller;

//import com.example.poject_a.utils.ApiResponse;
//import com.example.poject_a.utils.Constant;
//import com.example.poject_a.utils.JwtUtil;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.Map;
//
//@RestController
//@RequestMapping("/auth")
//public class AuthTokenRefreshController {
//
//    @Autowired
//    private RedisTemplate redisTemplate;
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @PostMapping("/refresh-token")
//    public ResponseEntity<ApiResponse<?>> refreshToken(@RequestBody Map<String, String> refreshTokenRequest) {
//        String refreshToken = refreshTokenRequest.get("refreshToken");
//
//        if (refreshToken == null || refreshToken.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error("AuthTokenController： refreshToken为空"));
//        }
//
//        // 验证 refresh token
//        try {
//            String userId = jwtUtil.getUserIdFromToken(refreshToken); // 提取用户 ID
//            if (userId == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("AuthTokenController： 查不到userid"));
//            }
//
//            // 检查 Redis 中是否存储了 Refresh Token
//            String Redis_refreshKey = Constant.Redis_RefreshToken + userId;
//            String storedRefreshToken = (String) redisTemplate.opsForValue().get(Redis_refreshKey);
//
//            if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Refresh token not found or expired"));
//            }
//
//            // 如果 Refresh Token 合法，生成新的 Access Token
//            String newAccessToken = jwtUtil.generateToken(userId, JwtUtil.ACCESS_TOKEN_EXPIRATION);
//            System.out.println(newAccessToken+"*****testingrefreshing");
//            return ResponseEntity.ok(ApiResponse.success(Map.of("accessToken", newAccessToken)));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Invalid refresh token"));
//        }
//    }
//}
