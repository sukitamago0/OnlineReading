package com.example.poject_a.utils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CookieUtils {
    private static final Logger LOG = LoggerFactory.getLogger(CookieUtils.class);

    public static void addCookie(HttpServletRequest request, HttpServletResponse response, String name, String value, String path, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setPath(path);
        cookie.setMaxAge(maxAge);
        configureCookie(request, cookie);
        response.addCookie(cookie);
        LOG.info("Set cookie: name={}, value={}, path={}, secure={}, domain={}", name, value, path, cookie.getSecure(), cookie.getDomain());
    }

    public static void clearCookie(HttpServletRequest request, HttpServletResponse response, String name, String path) {
        Cookie cookie = new Cookie(name, null);
        cookie.setPath(path);
        cookie.setMaxAge(0);
        configureCookie(request, cookie);
        response.addCookie(cookie);
        // 冗余清除：设置空值并立即过期
        Cookie redundantCookie = new Cookie(name, "");
        redundantCookie.setPath(path);
        redundantCookie.setMaxAge(0);
        configureCookie(request, redundantCookie);
        response.addCookie(redundantCookie);
        LOG.info("Clearing cookie: name={}, path={}, secure={}, domain={}", name, path, cookie.getSecure(), cookie.getDomain());
    }

    private static void configureCookie(HttpServletRequest request, Cookie cookie) {
        boolean isSecure = "https".equalsIgnoreCase(request.getScheme());
        cookie.setSecure(isSecure);
        cookie.setHttpOnly(true);
        String domain = getCookieDomain(request);
        if (domain != null) {
            cookie.setDomain(domain);
        }
    }

    private static String getCookieDomain(HttpServletRequest request) {
        String host = request.getServerName();
        if ("localhost".equals(host) || "127.0.0.1".equals(host)) {
            return null;
        }
        return host.startsWith("www.") ? host.substring(4) : host;
    }

    public static String getFromCookie(HttpServletRequest request, String valueName) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (valueName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}