package com.ordersystem.service;

import com.ordersystem.util.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RateLimitService {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitService.class);

    private final RedisUtil redisUtil;

    public RateLimitService(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }

    public boolean isAllowed(String key, int maxRequests, int windowSeconds) {
        try {
            String redisKey = "rate_limit:" + key;
            Long current = redisUtil.get(redisKey) != null ?
                    ((Number) redisUtil.get(redisKey)).longValue() : 0;

            if (current >= maxRequests) {
                logger.warn("请求过于频繁，key: {}, 当前请求数: {}, 限制: {}", key, current, maxRequests);
                return false;
            }

            if (current == 0) {
                redisUtil.set(redisKey, 1, windowSeconds, TimeUnit.SECONDS);
            } else {
                redisUtil.increment(redisKey);
            }
            return true;
        } catch (Exception e) {
            logger.error("限流检查异常，key: {}", key, e);
            return true;
        }
    }

    public long getCurrentCount(String key) {
        try {
            String redisKey = "rate_limit:" + key;
            Object value = redisUtil.get(redisKey);
            return value != null ? ((Number) value).longValue() : 0;
        } catch (Exception e) {
            logger.error("获取限流计数异常，key: {}", key, e);
            return 0;
        }
    }

    public void reset(String key) {
        String redisKey = "rate_limit:" + key;
        redisUtil.delete(redisKey);
    }
}