/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.core.type.TypeReference
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.mengweizhan.blog.service.CacheService
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.data.redis.core.StringRedisTemplate
 *  org.springframework.stereotype.Service
 */
package com.mengweizhan.blog.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class CacheService {
    private static final Logger log = LoggerFactory.getLogger(CacheService.class);
    private static final long REDIS_COOLDOWN_MS = 30_000L;

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final ConcurrentHashMap<String, AtomicLong> localVersions = new ConcurrentHashMap<>();
    private volatile long redisSkipUntilMs = 0L;

    public CacheService(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    private boolean redisAvailable() {
        return System.currentTimeMillis() >= this.redisSkipUntilMs;
    }

    private void markRedisDown(String action, String key, Exception e) {
        this.redisSkipUntilMs = System.currentTimeMillis() + REDIS_COOLDOWN_MS;
        log.warn("Redis {} 失败 key={}，30s 内直接回落数据库：{}", action, key, e.getMessage());
    }

    public <T> List<T> getCachedList(String key, TypeReference<List<T>> type, Supplier<List<T>> loader) {
        return this.getCached(key, type, Duration.ofMinutes(10L), loader);
    }

    public <T> T getCached(String key, TypeReference<T> type, Duration ttl, Supplier<T> loader) {
        if (this.redisAvailable()) {
            try {
                String json = this.redis.opsForValue().get(key);
                if (json != null && !json.isBlank()) {
                    return this.mapper.readValue(json, type);
                }
            } catch (Exception e) {
                this.markRedisDown("读缓存", key, e);
            }
        }
        T result = loader.get();
        if (result != null && this.redisAvailable()) {
            try {
                this.redis.opsForValue().set(key, this.mapper.writeValueAsString(result), ttl);
            } catch (Exception e) {
                this.markRedisDown("写缓存", key, e);
            }
        }
        return result;
    }

    public <T> T getCached(String key, Class<T> type, Duration ttl, Supplier<T> loader) {
        if (this.redisAvailable()) {
            try {
                String json = this.redis.opsForValue().get(key);
                if (json != null && !json.isBlank()) {
                    return this.mapper.readValue(json, type);
                }
            } catch (Exception e) {
                this.markRedisDown("读缓存", key, e);
            }
        }
        T result = loader.get();
        if (result != null && this.redisAvailable()) {
            try {
                this.redis.opsForValue().set(key, this.mapper.writeValueAsString(result), ttl);
            } catch (Exception e) {
                this.markRedisDown("写缓存", key, e);
            }
        }
        return result;
    }

    public String version(String namespace) {
        String vKey = "cache:v:" + namespace;
        if (this.redisAvailable()) {
            try {
                String v = this.redis.opsForValue().get(vKey);
                if (v != null && !v.isBlank()) {
                    return v;
                }
                return "0";
            } catch (Exception e) {
                this.markRedisDown("读版本号", vKey, e);
            }
        }
        return String.valueOf(this.localVersions.computeIfAbsent(namespace, k -> new AtomicLong(0L)).get());
    }

    public void bumpVersion(String... namespaces) {
        for (String ns : namespaces) {
            this.localVersions.computeIfAbsent(ns, k -> new AtomicLong(0L)).incrementAndGet();
            if (!this.redisAvailable()) {
                continue;
            }
            String vKey = "cache:v:" + ns;
            try {
                this.redis.opsForValue().increment(vKey);
            } catch (Exception e) {
                this.markRedisDown("递增版本号", vKey, e);
            }
        }
    }

    public void evict(String... keys) {
        if (!this.redisAvailable()) {
            return;
        }
        try {
            for (String key : keys) {
                this.redis.delete(key);
            }
        } catch (Exception e) {
            this.markRedisDown("清缓存", String.join(",", keys), e);
        }
    }
}


