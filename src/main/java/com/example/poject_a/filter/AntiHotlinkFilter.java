package com.example.poject_a.filter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.poject_a.utils.ApiResponse;
import com.example.poject_a.utils.Constant;
import com.example.poject_a.utils.CookieUtils;
import com.example.poject_a.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class AntiHotlinkFilter extends OncePerRequestFilter {
    private static final Logger LOG = LoggerFactory.getLogger(AntiHotlinkFilter.class);
    private static final String VALID_REFERER_PREFIX = "http://localhost:5173";

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String uri = request.getRequestURI();
        LOG.info("AntiHotlinkFilter: URI={}", uri);

        //websocket pass
        if (uri.startsWith("/ws")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!uri.startsWith("/books/Reading/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String referer = request.getHeader("Referer");
        if (!StringUtils.hasText(referer) || !referer.startsWith(VALID_REFERER_PREFIX)) {
            LOG.warn("Invalid Referer: {}", referer);
            sendError(response, HttpServletResponse.SC_FORBIDDEN, "非法来源");
            return;
        }

        String accessToken = CookieUtils.getFromCookie(request, "accessToken");
        int maxRequests = 100;
        if (StringUtils.hasText(accessToken)) {
            try {
                jwtUtil.verifyToken(accessToken);
                String userId = jwtUtil.getUserIdFromToken(accessToken);
                String redisKey = Constant.Redis_User + userId;
                Object user = redisTemplate.opsForValue().get(redisKey);
                if (user == null) {
                    LOG.warn("User session expired in Redis: userId={}", userId);
                    sendError(response, HttpServletResponse.SC_FORBIDDEN, "用户会话已过期");
                    return;
                }
                maxRequests = 100;
                LOG.info("Validated logged-in user: userId={}", userId);
            } catch (JWTVerificationException e) {
                LOG.warn("AccessToken verification failed: {}", e.getMessage());
            }
        } else {
            // 支持 Header 和查询参数
            String tempToken = request.getHeader("X-Anti-Hotlink-Token");
            if (!StringUtils.hasText(tempToken)) {
                tempToken = request.getParameter("tempToken"); // 回退兼容
            }
            if (!StringUtils.hasText(tempToken)) {
                LOG.warn("Missing tempToken for non-logged-in user");
                sendError(response, HttpServletResponse.SC_FORBIDDEN, "缺少访问令牌");
                return;
            }
            String redisKey = "tempToken:" + tempToken;
            String storedValue = redisTemplate.opsForValue().get(redisKey);
            if (storedValue == null) {
                LOG.warn("Invalid or expired tempToken: {}", tempToken);
                sendError(response, HttpServletResponse.SC_FORBIDDEN, "临时令牌无效或已过期");
                return;
            }
            maxRequests = 20;
            LOG.info("Validated tempToken: {}", tempToken);
        }

        String rateLimitKey = "rate:" + request.getRemoteAddr();
        Long requestCount = redisTemplate.opsForValue().increment(rateLimitKey);
        if (requestCount == 1) {
            redisTemplate.expire(rateLimitKey, 1, TimeUnit.MINUTES);
        }
        if (requestCount > maxRequests) {
            LOG.warn("Request rate limit exceeded: IP={}, limit={}", request.getRemoteAddr(), maxRequests);
            sendError(response, HttpServletResponse.SC_FORBIDDEN, "请求过于频繁，请稍后再试");
            return;
        }

        LOG.info("Anti-hotlink check passed");
        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        ApiResponse<String> apiResponse = ApiResponse.error(message);
        response.getWriter().write(new ObjectMapper().writeValueAsString(apiResponse));
    }
}