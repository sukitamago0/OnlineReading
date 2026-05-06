package com.example.poject_a.controller;

import com.example.poject_a.entity.User;
import com.example.poject_a.req.RegisterReq;
import com.example.poject_a.resp.UserLoginResp;
import com.example.poject_a.service.impl.UserServiceImpl;
import com.example.poject_a.utils.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/auth")
public class AuthUserController {

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final Logger LOG = LoggerFactory.getLogger(UserServiceImpl.class);


    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(
            @Valid @RequestBody RegisterReq registerReq) {
        try {
            // 注册用户
            User user = userService.registerUser(registerReq);

            // 返回用户信息（不含敏感信息）
            UserLoginResp resp = CopyUtil.copy(user, UserLoginResp.class);
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("user", resp);

            LOG.info("用户注册成功: {}", registerReq.getEmail());
            return ApiResponse.success(responseData);
        } catch (RuntimeException e) {
            LOG.warn("注册失败: {}", e.getMessage());
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            LOG.error("注册过程中发生错误", e);
            return ApiResponse.error("服务器内部错误");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(
            @RequestParam String email,
            @RequestParam String password,
            HttpServletRequest request, // 添加 request 参数
            HttpServletResponse response) {
        User user = userService.getUserByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            LOG.info("未发现账号或密码不正确, 用户输入: {}, 数据库中的密码: [已加密]", email);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.authError("not found user or psw error"));
        }

        String accessToken = jwtUtil.generateToken(String.valueOf(user.getId()), JwtUtil.ACCESS_TOKEN_EXPIRATION);
        LOG.info("AuthLoginController 生成accessToken：{}", accessToken);

        String refreshToken = jwtUtil.generateToken(String.valueOf(user.getId()), JwtUtil.REFRESH_TOKEN_EXPIRATION);
        LOG.info("AuthLoginController 生成refreshToken：{}", refreshToken);

        String refreshTokenKey = Constant.Redis_RefreshToken + user.getId();
        redisTemplate.opsForValue().set(refreshTokenKey, refreshToken, JwtUtil.REFRESH_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);
        LOG.info("AuthLoginController 以id=" + refreshTokenKey + ",存储refreshToken.");

        String userKey = Constant.Redis_User + user.getId();
        redisTemplate.opsForValue().set(userKey, user, JwtUtil.REFRESH_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);
        LOG.info("AuthLoginController 以id=" + refreshTokenKey + ",存储User对象.");

        addHttpOnlyCookie(request, response, "accessToken", accessToken, JwtUtil.REFRESH_TOKEN_EXPIRATION);
        addHttpOnlyCookieWithPath(request, response, "refreshToken", refreshToken, JwtUtil.REFRESH_TOKEN_EXPIRATION, "/auth/refresh-token");

        UserLoginResp resp = CopyUtil.copy(user, UserLoginResp.class);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("user", resp);
        return ResponseEntity.ok(ApiResponse.success(responseData));
    }

//    @PostMapping("/login")
//    public ApiResponse<Map<String, Object>> login(
//            @Valid @RequestBody LoginReq loginRequest,
//            HttpServletResponse response) {
//        try {
//            // 验证用户
//            User user = userService.getUserByEmail(loginRequest.getEmail());
//            if (user == null || !loginRequest.getPassword().equals(user.getPassword())) {
//                return ApiResponse.authError("用户名或密码错误");
//            }
//
//            // 检查账户状态
//            if (user.getStatus() != 1) {
//                return ApiResponse.authError("账户已被禁用");
//            }
//
//            // 生成令牌
//            String accessToken = jwtUtil.generateToken(String.valueOf(user.getId()),
//                    JwtUtil.ACCESS_TOKEN_EXPIRATION);
//            String refreshToken = jwtUtil.generateToken(String.valueOf(user.getId()),
//                    JwtUtil.REFRESH_TOKEN_EXPIRATION);
//
//            // 存储令牌和用户信息到Redis
//            String refreshTokenKey = Constant.Redis_RefreshToken + user.getId();
//            String userKey = Constant.Redis_User + user.getId();
//            redisTemplate.opsForValue().set(refreshTokenKey, refreshToken,
//                    JwtUtil.REFRESH_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);
//            redisTemplate.opsForValue().set(userKey, user,
//                    JwtUtil.REFRESH_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);
//
//            // 设置Cookie
//            addHttpOnlyCookie(response, "accessToken", accessToken, JwtUtil.ACCESS_TOKEN_EXPIRATION);
//            addHttpOnlyCookieWithPath(response, "refreshToken", refreshToken,
//                    JwtUtil.REFRESH_TOKEN_EXPIRATION, "/auth/refresh-token");
//
//            // 返回用户信息
//            UserLoginResp resp = CopyUtil.copy(user, UserLoginResp.class);
//            Map<String, Object> responseData = new HashMap<>();
//            responseData.put("user", resp);
//
//            return ApiResponse.success(responseData);
//        } catch (Exception e) {
//            LOG.error("登录失败", e);
//            return ApiResponse.error("服务器错误");
//        }
//    }



    @PostMapping("/refresh-token")//*****具体逻辑可以迁移至service
    public ResponseEntity<ApiResponse<?>> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        // 从 HttpOnly Cookie 中获取 Refresh Token
        String refreshToken = CookieUtils.getFromCookie(request,"refreshToken");

        if (refreshToken == null || refreshToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error("AuthTokenController： refreshToken为空"));
        }

        // 验证 refresh token
        try {
            String userId = jwtUtil.getUserIdFromToken(refreshToken); // 提取用户 ID
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("AuthTokenController： 查不到userid"));
            }

            // 检查 Redis 中是否存储了 Refresh Token
            String Redis_refreshKey = Constant.Redis_RefreshToken + userId;
            String storedRefreshToken = (String) redisTemplate.opsForValue().get(Redis_refreshKey);

            if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Refresh token not found or expired"));
            }

            // 如果 Refresh Token 合法，生成新的 Access Token
            String newAccessToken = jwtUtil.generateToken(userId, JwtUtil.ACCESS_TOKEN_EXPIRATION);
            System.out.println(newAccessToken + "*****testingrefreshing");

            // 将新的 Access Token 存储到 HttpOnly Cookie 中
            addHttpOnlyCookie(request, response, "accessToken", newAccessToken, JwtUtil.REFRESH_TOKEN_EXPIRATION);

            return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("refreshtoken 不应该的错误"));
        }
    }


    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(HttpServletRequest request, HttpServletResponse response) {
        String accessToken = CookieUtils.getFromCookie(request, "accessToken");
        if (accessToken == null || accessToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("auth/logout:error(未找到 token)"));
        }

        CookieUtils.clearCookie(request, response, "accessToken", "/");
        CookieUtils.clearCookie(request, response, "refreshToken", "/auth/refresh-token");

        String userId = jwtUtil.getUserIdFromToken(accessToken);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("auth/logout:error(无效 token)"));
        }

        String Redis_refreshKey = Constant.Redis_RefreshToken + userId;
        redisTemplate.delete(Redis_refreshKey);

        String Redis_userKey = Constant.Redis_User + userId;
        redisTemplate.delete(Redis_userKey);

        return ResponseEntity.ok(ApiResponse.success("success logout"));
    }


    private void addHttpOnlyCookie(HttpServletRequest request, HttpServletResponse response, String name, String value, long maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure("https".equalsIgnoreCase(request.getScheme())); // 动态设置
        cookie.setPath("/");
        cookie.setMaxAge((int) (maxAge / 1000));
        response.addCookie(cookie);
        LOG.info("Set cookie: name={}, value={}, path=/, secure={}", name, value, cookie.getSecure());
    }

    private void addHttpOnlyCookieWithPath(HttpServletRequest request, HttpServletResponse response, String name, String value, long maxAge, String path) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure("https".equalsIgnoreCase(request.getScheme())); // 动态设置
        cookie.setPath(path);
        cookie.setMaxAge((int) (maxAge / 1000));
        response.addCookie(cookie);
        LOG.info("Set cookie: name={}, value={}, path={}, secure={}", name, value, path, cookie.getSecure());
    }


    // 从请求的 Cookie 中获取 Refresh Token
//    private String getRefreshTokenFromCookie(HttpServletRequest request) {
//        Cookie[] cookies = request.getCookies();
//        if (cookies != null) {
//            for (Cookie cookie : cookies) {
//                if ("refreshToken".equals(cookie.getName())) { // 获取 Cookie 中的 refreshToken
//                    return cookie.getValue();
//                }
//            }
//        }
//        return null;
//    }
}