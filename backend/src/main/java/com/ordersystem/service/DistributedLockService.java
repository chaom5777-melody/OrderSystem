package com.ordersystem.service;

import com.ordersystem.util.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class DistributedLockService {

    private static final Logger logger = LoggerFactory.getLogger(DistributedLockService.class);
    private static final String LOCK_PREFIX = "lock:";

    private final RedisUtil redisUtil;

    public DistributedLockService(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }

    public boolean tryLock(String key, long timeoutSeconds) {
        String lockKey = LOCK_PREFIX + key;
        Boolean success = redisUtil.setIfAbsent(lockKey, Thread.currentThread().getName(), timeoutSeconds, TimeUnit.SECONDS);
        if (Boolean.TRUE.equals(success)) {
            logger.debug("获取分布式锁成功: {}", lockKey);
            return true;
        }
        logger.debug("获取分布式锁失败: {}", lockKey);
        return false;
    }

    public void unlock(String key) {
        String lockKey = LOCK_PREFIX + key;
        redisUtil.delete(lockKey);
        logger.debug("释放分布式锁: {}", lockKey);
    }

    public boolean tryLockWithRetry(String key, long timeoutSeconds, int maxRetries, long retryIntervalMs) {
        for (int i = 0; i < maxRetries; i++) {
            if (tryLock(key, timeoutSeconds)) {
                return true;
            }
            try {
                Thread.sleep(retryIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }
}