package com.ordersystem.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitInterceptor.class);
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    // 普通API限流配置
    private static final int NORMAL_REQUESTS_PER_MINUTE = 100;
    private static final int NORMAL_REQUESTS_PER_SECOND = 20;

    // 登录API限流配置（更严格）
    private static final int LOGIN_REQUESTS_PER_MINUTE = 10;
    private static final int LOGIN_REQUESTS_PER_SECOND = 2;

    private Bucket createBucket(String path) {
        if (path.contains("/login") || path.contains("/auth")) {
            // 对登录接口进行更严格的限流
            Bandwidth limit = Bandwidth.classic(LOGIN_REQUESTS_PER_MINUTE,
                    Refill.intervally(LOGIN_REQUESTS_PER_MINUTE, Duration.ofMinutes(1)));
            return Bucket.builder().addLimit(limit).build();
        } else {
            // 普通API限流
            Bandwidth limit = Bandwidth.classic(NORMAL_REQUESTS_PER_MINUTE,
                    Refill.intervally(NORMAL_REQUESTS_PER_MINUTE, Duration.ofMinutes(1)));
            return Bucket.builder().addLimit(limit).build();
        }
    }

    private Bucket getBucket(String key, String path) {
        return buckets.computeIfAbsent(key, k -> createBucket(path));
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String clientIp = getClientIp(request);
        String path = request.getRequestURI();
        String method = request.getMethod();
        String bucketKey = clientIp + ":" + path;

        Bucket bucket = getBucket(bucketKey, path);

        if (bucket.tryConsume(1)) {
            response.addHeader("X-Rate-Limit-Remaining", String.valueOf(bucket.getAvailableTokens()));
            response.addHeader("X-Rate-Limit-Reset", String.valueOf(System.currentTimeMillis() + 60000)); // 1分钟后重置
            return true;
        } else {
            logger.warn("限流触发 - IP: {}, 路径: {}, 方法: {}", clientIp, path, method);
            response.setStatus(429); // 429 Too Many Requests
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\"}");
            return false;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}