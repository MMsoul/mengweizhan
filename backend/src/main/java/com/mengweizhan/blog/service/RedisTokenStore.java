/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.JsonNode
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  com.mengweizhan.blog.service.RedisTokenStore
 *  com.mengweizhan.blog.service.TokenService$TokenInfo
 *  com.mengweizhan.blog.service.TokenStore
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
 *  org.springframework.data.redis.core.Cursor
 *  org.springframework.data.redis.core.ScanOptions
 *  org.springframework.data.redis.core.StringRedisTemplate
 *  org.springframework.stereotype.Service
 */
package com.mengweizhan.blog.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mengweizhan.blog.service.TokenService;
import com.mengweizhan.blog.service.TokenStore;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name={"app.token-store"}, havingValue="redis", matchIfMissing=true)
public class RedisTokenStore
implements TokenStore {
    private static final Logger log = LoggerFactory.getLogger(RedisTokenStore.class);
    private static final String KEY_PREFIX = "mwz:token:";
    private final StringRedisTemplate redis;
    private final ObjectMapper mapper = new ObjectMapper();

    public RedisTokenStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void store(String token, TokenService.TokenInfo info, Duration ttl) {
        try {
            String json = this.mapper.writeValueAsString(this.mapper.createObjectNode().put("uid", info.uid()).put("username", info.username()).put("expiresAt", info.expiresAt().toString()));
            this.redis.opsForValue().set((KEY_PREFIX + token), json, ttl);
        }
        catch (Exception e) {
            log.error("token \u5b58\u5165 Redis \u5931\u8d25", (Throwable)e);
            throw new IllegalStateException("token \u5b58\u50a8\u5931\u8d25", e);
        }
    }

    public TokenService.TokenInfo load(String token) {
        String json = (String)this.redis.opsForValue().get((KEY_PREFIX + token));
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonNode n = this.mapper.readTree(json);
            return new TokenService.TokenInfo(n.get("uid").asText(), n.get("username").asText(), Instant.parse(n.get("expiresAt").asText()));
        }
        catch (Exception e) {
            log.warn("token \u89e3\u6790\u5931\u8d25\uff0c\u5df2\u6309\u5931\u6548\u5904\u7406\uff1a{}", e.getMessage());
            return null;
        }
    }

    public void delete(String token) {
        try {
            this.redis.delete((KEY_PREFIX + token));
        }
        catch (Exception e) {
            log.warn("token \u5220\u9664\u5931\u8d25\uff1a{}", e.getMessage());
        }
    }

    public void revokeAllForUser(String uid) {
        try (Cursor<String> cursor = this.redis.scan(ScanOptions.scanOptions().match("mwz:token:*").count(200L).build())) {
            while (cursor.hasNext()) {
                String key = cursor.next();
                String json = (String) this.redis.opsForValue().get( key);
                if (json == null || json.isBlank()) {
                    continue;
                }
                try {
                    JsonNode n = this.mapper.readTree(json);
                    if (!uid.equals(n.path("uid").asText(null))) {
                        continue;
                    }
                    this.redis.delete( key);
                } catch (Exception ignored) {
                    // 单条解析失败跳过，继续扫描
                }
            }
        } catch (Exception e) {
            log.error("按用户吊销 token 失败 uid={}",  uid,  e);
            throw new IllegalStateException("token 吊销失败", e);
        }
    }
}

