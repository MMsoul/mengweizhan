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
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class CacheService {
    private static final Logger log = LoggerFactory.getLogger(CacheService.class);
    private final StringRedisTemplate redis;
    private final ObjectMapper mapper = new ObjectMapper();

    public CacheService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public <T> List<T> getCachedList(String key, TypeReference<List<T>> type, Supplier<List<T>> loader) {
        try {
            String json = (String)this.redis.opsForValue().get(key);
            if (json != null && !json.isBlank()) {
                return (List)this.mapper.readValue(json, type);
            }
        }
        catch (Exception e) {
            log.warn("Redis \u8bfb\u7f13\u5b58\u5931\u8d25 key={}\uff0c\u56de\u843d\u5230\u6570\u636e\u5e93\uff1a{}", key, e.getMessage());
        }
        List<T> result = loader.get();
        try {
            this.redis.opsForValue().set(key, this.mapper.writeValueAsString(result), Duration.ofMinutes(10L));
        }
        catch (Exception e) {
            log.warn("Redis \u5199\u7f13\u5b58\u5931\u8d25 key={}\uff1a{}", key, e.getMessage());
        }
        return result;
    }

    public void evict(String ... keys) {
        try {
            for (String key : keys) {
                this.redis.delete(key);
            }
        }
        catch (Exception e) {
            log.warn("Redis \u6e05\u7f13\u5b58\u5931\u8d25\uff1a{}", e.getMessage());
        }
    }
}

