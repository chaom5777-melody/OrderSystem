package com.ordersystem.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    // 内存缓存，作为Redis的备选方案
    private final Map<String, Object> memoryCache = new HashMap<>();
    private boolean redisAvailable = true;

    public RedisUtil() {
        // 初始化时检测Redis的可用性
        if (redisTemplate != null) {
            try {
                redisTemplate.getConnectionFactory().getConnection();
                redisAvailable = true;
            } catch (Exception e) {
                redisAvailable = false;
            }
        } else {
            redisAvailable = false;
        }
    }

    public void set(String key, Object value) {
        if (redisTemplate != null && redisAvailable) {
            try {
                redisTemplate.opsForValue().set(key, value);
            } catch (Exception e) {
                redisAvailable = false;
                memoryCache.put(key, value);
            }
        } else {
            memoryCache.put(key, value);
        }
    }

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        if (redisTemplate != null && redisAvailable) {
            try {
                redisTemplate.opsForValue().set(key, value, timeout, unit);
            } catch (Exception e) {
                redisAvailable = false;
                memoryCache.put(key, value);
            }
        } else {
            memoryCache.put(key, value);
        }
    }

    public Object get(String key) {
        if (redisTemplate != null && redisAvailable) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception e) {
                redisAvailable = false;
                return memoryCache.get(key);
            }
        } else {
            return memoryCache.get(key);
        }
    }

    public Boolean delete(String key) {
        if (redisTemplate != null && redisAvailable) {
            try {
                return redisTemplate.delete(key);
            } catch (Exception e) {
                redisAvailable = false;
                return memoryCache.remove(key) != null;
            }
        } else {
            return memoryCache.remove(key) != null;
        }
    }

    public Boolean hasKey(String key) {
        if (redisTemplate != null && redisAvailable) {
            try {
                return redisTemplate.hasKey(key);
            } catch (Exception e) {
                redisAvailable = false;
                return memoryCache.containsKey(key);
            }
        } else {
            return memoryCache.containsKey(key);
        }
    }

    public Boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        if (redisTemplate != null && redisAvailable) {
            try {
                return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
            } catch (Exception e) {
                redisAvailable = false;
                return memoryCache.putIfAbsent(key, value) == null;
            }
        } else {
            return memoryCache.putIfAbsent(key, value) == null;
        }
    }

    public Boolean expire(String key, long timeout, TimeUnit unit) {
        if (redisTemplate != null && redisAvailable) {
            try {
                return redisTemplate.expire(key, timeout, unit);
            } catch (Exception e) {
                redisAvailable = false;
                return true;
            }
        } else {
            return true;
        }
    }

    public Long getExpire(String key) {
        if (redisTemplate != null && redisAvailable) {
            try {
                return redisTemplate.getExpire(key);
            } catch (Exception e) {
                redisAvailable = false;
                return memoryCache.containsKey(key) ? 60L : 0L;
            }
        } else {
            return memoryCache.containsKey(key) ? 60L : 0L;
        }
    }

    public void increment(String key) {
        if (redisTemplate != null && redisAvailable) {
            try {
                redisTemplate.opsForValue().increment(key);
            } catch (Exception e) {
                redisAvailable = false;
                Object value = memoryCache.get(key);
                if (value instanceof Long) {
                    memoryCache.put(key, ((Long) value) + 1);
                } else {
                    memoryCache.put(key, 1L);
                }
            }
        } else {
            Object value = memoryCache.get(key);
            if (value instanceof Long) {
                memoryCache.put(key, ((Long) value) + 1);
            } else {
                memoryCache.put(key, 1L);
            }
        }
    }

    public void increment(String key, long delta) {
        if (redisTemplate != null && redisAvailable) {
            try {
                redisTemplate.opsForValue().increment(key, delta);
            } catch (Exception e) {
                redisAvailable = false;
                Object value = memoryCache.get(key);
                if (value instanceof Long) {
                    memoryCache.put(key, ((Long) value) + delta);
                } else {
                    memoryCache.put(key, delta);
                }
            }
        } else {
            Object value = memoryCache.get(key);
            if (value instanceof Long) {
                memoryCache.put(key, ((Long) value) + delta);
            } else {
                memoryCache.put(key, delta);
            }
        }
    }

    public void decrement(String key) {
        if (redisTemplate != null && redisAvailable) {
            try {
                redisTemplate.opsForValue().decrement(key);
            } catch (Exception e) {
                redisAvailable = false;
                Object value = memoryCache.get(key);
                if (value instanceof Long) {
                    memoryCache.put(key, ((Long) value) - 1);
                } else {
                    memoryCache.put(key, -1L);
                }
            }
        } else {
            Object value = memoryCache.get(key);
            if (value instanceof Long) {
                memoryCache.put(key, ((Long) value) - 1);
            } else {
                memoryCache.put(key, -1L);
            }
        }
    }

    public void decrement(String key, long delta) {
        if (redisTemplate != null && redisAvailable) {
            try {
                redisTemplate.opsForValue().decrement(key, delta);
            } catch (Exception e) {
                redisAvailable = false;
                Object value = memoryCache.get(key);
                if (value instanceof Long) {
                    memoryCache.put(key, ((Long) value) - delta);
                } else {
                    memoryCache.put(key, -delta);
                }
            }
        } else {
            Object value = memoryCache.get(key);
            if (value instanceof Long) {
                memoryCache.put(key, ((Long) value) - delta);
            } else {
                memoryCache.put(key, -delta);
            }
        }
    }

    public void hashPut(String key, String hashKey, Object value) {
        if (redisTemplate != null && redisAvailable) {
            try {
                redisTemplate.opsForHash().put(key, hashKey, value);
            } catch (Exception e) {
                redisAvailable = false;
                Map<String, Object> hashMap = (Map<String, Object>) memoryCache.get(key);
                if (hashMap == null) {
                    hashMap = new HashMap<>();
                    memoryCache.put(key, hashMap);
                }
                hashMap.put(hashKey, value);
            }
        } else {
            Map<String, Object> hashMap = (Map<String, Object>) memoryCache.get(key);
            if (hashMap == null) {
                hashMap = new HashMap<>();
                memoryCache.put(key, hashMap);
            }
            hashMap.put(hashKey, value);
        }
    }

    public Object hashGet(String key, String hashKey) {
        if (redisTemplate != null && redisAvailable) {
            try {
                return redisTemplate.opsForHash().get(key, hashKey);
            } catch (Exception e) {
                redisAvailable = false;
                Map<String, Object> hashMap = (Map<String, Object>) memoryCache.get(key);
                return hashMap != null ? hashMap.get(hashKey) : null;
            }
        } else {
            Map<String, Object> hashMap = (Map<String, Object>) memoryCache.get(key);
            return hashMap != null ? hashMap.get(hashKey) : null;
        }
    }

    public void hashDelete(String key, Object... hashKeys) {
        if (redisTemplate != null && redisAvailable) {
            try {
                redisTemplate.opsForHash().delete(key, hashKeys);
            } catch (Exception e) {
                redisAvailable = false;
                Map<String, Object> hashMap = (Map<String, Object>) memoryCache.get(key);
                if (hashMap != null) {
                    for (Object hashKey : hashKeys) {
                        hashMap.remove(hashKey);
                    }
                }
            }
        } else {
            Map<String, Object> hashMap = (Map<String, Object>) memoryCache.get(key);
            if (hashMap != null) {
                for (Object hashKey : hashKeys) {
                    hashMap.remove(hashKey);
                }
            }
        }
    }

    public Boolean hashHasKey(String key, String hashKey) {
        if (redisTemplate != null && redisAvailable) {
            try {
                return redisTemplate.opsForHash().hasKey(key, hashKey);
            } catch (Exception e) {
                redisAvailable = false;
                Map<String, Object> hashMap = (Map<String, Object>) memoryCache.get(key);
                return hashMap != null && hashMap.containsKey(hashKey);
            }
        } else {
            Map<String, Object> hashMap = (Map<String, Object>) memoryCache.get(key);
            return hashMap != null && hashMap.containsKey(hashKey);
        }
    }
}