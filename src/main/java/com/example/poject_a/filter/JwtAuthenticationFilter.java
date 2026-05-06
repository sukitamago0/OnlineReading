package com.example.poject_a.filter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.poject_a.service.UserService;
import com.example.poject_a.utils.ApiResponse;
import com.example.poject_a.utils.Constant;
import com.example.poject_a.utils.CookieUtils;
import com.example.poject_a.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger LOG = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @Qualifier("redisTemplate")
    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        //websocket pass
        if (request.getRequestURI().startsWith("/ws")) {
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = CookieUtils.getFromCookie(request, "accessToken");
        LOG.info("JWTFilt: accessToken from cookie={}", accessToken);

        if (!StringUtils.hasText(accessToken)) {
            LOG.info("JWTFilt: no accessToken, 放行给其他过滤器");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            LOG.info("JWTFilt: 验证 token...");
            jwtUtil.verifyToken(accessToken);
            LOG.info("JWTFilt: token 验证通过");
        } catch (JWTVerificationException e) {
            LOG.warn("JWTFilt: token 验证失败: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 改为 int 值 401
            response.setContentType("application/json");
            ApiResponse<String> apiResponse = ApiResponse.authError("Token_expired");
            response.getWriter().write(new ObjectMapper().writeValueAsString(apiResponse));
            clearCookie_accessToken(response, "accessToken");
            return;
        }

        String userId = jwtUtil.getUserIdFromToken(accessToken);
        Object object = redisTemplate.opsForValue().get(Constant.Redis_User + userId);
        if (object == null) {
            LOG.warn("JWTFilt: Redis 中无用户信息，可能已退出登录");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 改为 int 值 401
            response.setContentType("application/json");
            ApiResponse<String> apiResponse = ApiResponse.authError("User session expired");
            response.getWriter().write(new ObjectMapper().writeValueAsString(apiResponse));
            clearCookie_accessToken(response, "accessToken");
            return;
        }

        LOG.info("JWTFilt: 从 Redis 找到用户: {}", object);
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(userId, null, null);
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        filterChain.doFilter(request, response);
    }

    private void clearCookie_accessToken(HttpServletResponse response, String cookieName) {
        Cookie cookie = new Cookie(cookieName, null);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        response.addCookie(cookie);
    }
}

//
//@Component
//public class JwtAuthenticationFilter extends OncePerRequestFilter {
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Autowired
//    private UserService userService;
//
//    @Qualifier("redisTemplate")
//    @Autowired
//    private RedisTemplate redisTemplate;
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
//            throws ServletException, IOException {
//
//        // 获取请求中的 accessToken
//        String accessToken = CookieUtils.getFromCookie(request, "accessToken");
//        System.out.println("JWTFilt: accessToken=" + accessToken);  // 打印 accessToken
//
//        // 如果没有 accessToken，直接放行
//        if (!StringUtils.hasText(accessToken)) {
//            System.out.println("JWTFilt: no accessToken, 放行给其他过滤器");
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        // 如果有 token，则验证该 token 是否有效
//        try {
//            System.out.println("JWTFilt: 验证 token...");
//            jwtUtil.verifyToken(accessToken);  // 验证 token
//            System.out.println("JWTFilt: token 验证通过");
//
//        } catch (JWTVerificationException e) {
//            // 验证失败，返回 401 错误，清除过期的 token
//            System.out.println("JWTFilt: token 验证失败: " + e.getMessage());
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            response.setContentType("application/json");
//            ApiResponse<String> apiResponse = ApiResponse.authError("Token_expired");
//            response.getWriter().write(new ObjectMapper().writeValueAsString(apiResponse));
//            clearCookie_accessToken(response, "accessToken");
//            e.printStackTrace();
//            return;  // 不调用 filterChain.doFilter，避免继续处理
//        }
//
//        // 如果 token 验证通过，继续从 Redis 获取用户信息
//        String userId;
//        try {
//            userId = jwtUtil.getUserIdFromToken(accessToken);  // 从 token 获取用户 ID
//        } catch (Exception e) {
//            e.printStackTrace();
//            throw new RuntimeException("jwtFilt redis异常 不应该发生的错误");
//        }
//
//        // 从 Redis 获取用户信息
//        Object object = redisTemplate.opsForValue().get(Constant.Redis_User + userId);
//
//        if (object != null) {
//            // 如果在 Redis 中找到用户信息，设置 SecurityContext
//            System.out.println("JWTFilt: 从 Redis 找到用户: " + object);
//            UsernamePasswordAuthenticationToken authenticationToken = new
//                    UsernamePasswordAuthenticationToken(userId, null, null);
//            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
//
//        } else {
//            // 如果 Redis 中没有找到，尝试从数据库中查询
//            User user = userService.getUserById(Long.valueOf(userId));
//            if (user != null) {
//                System.out.println("JWTFilt: 从数据库找到用户: " + user);
//                UsernamePasswordAuthenticationToken authenticationToken = new
//                        UsernamePasswordAuthenticationToken(userId, null, null);
//                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
//            } else {
//                System.out.println("JWTFilt: Redis 和数据库都找不到用户");
//                throw new RuntimeException("JWTFilt: Redis 和数据库都找不到用户");
//            }
//        }
//
//        // 放行请求
//        filterChain.doFilter(request, response);
//    }
//
//    private void clearCookie_accessToken(HttpServletResponse response, String cookieName) {
//        Cookie cookie = new Cookie(cookieName, null);
//        cookie.setMaxAge(0);
//        cookie.setPath("/");
//        cookie.setHttpOnly(true);
//        cookie.setSecure(false);
//        response.addCookie(cookie);
//    }
//}
