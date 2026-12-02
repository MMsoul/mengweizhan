/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.service.TokenService
 *  com.mengweizhan.blog.service.TokenService$TokenInfo
 *  com.mengweizhan.blog.service.TokenStore
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.stereotype.Service
 *  org.springframework.web.server.ResponseStatusException
 */
package com.mengweizhan.blog.service;

import com.mengweizhan.blog.service.TokenService;
import com.mengweizhan.blog.service.TokenStore;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TokenService {
    public record TokenInfo(String uid, String username, Instant expiresAt) {
    }

    private static final Logger log = LoggerFactory.getLogger(TokenService.class);
    private final long ttlSeconds;
    private final TokenStore store;

    public TokenService(TokenStore store, @Value(value="${app.token-ttl-seconds:86400}") long ttlSeconds) {
        this.store = store;
        this.ttlSeconds = ttlSeconds;
    }

    public String issue(String uid, String username) {
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        TokenInfo info = new TokenInfo(uid, username, Instant.now().plusSeconds(this.ttlSeconds));
        try {
            this.store.store(token, info, Duration.ofSeconds(this.ttlSeconds));
        }
        catch (Exception e) {
            log.error("token \u7b7e\u53d1\u5931\u8d25\uff08\u5b58\u50a8\u4e0d\u53ef\u7528\uff09", (Throwable)e);
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.SERVICE_UNAVAILABLE, "\u767b\u5f55\u670d\u52a1\u6682\u65f6\u4e0d\u53ef\u7528\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5");
        }
        return token;
    }

    public TokenInfo validate(String token) {
        TokenInfo info;
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            info = this.store.load(token);
        }
        catch (Exception e) {
            log.warn("token \u6821\u9a8c\u5931\u8d25\uff08\u5b58\u50a8\u4e0d\u53ef\u7528\uff09\uff0c\u6309\u672a\u767b\u5f55\u5904\u7406\uff1a{}", e.getMessage());
            return null;
        }
        if (info == null) {
            return null;
        }
        if (Instant.now().isAfter(info.expiresAt())) {
            try {
                this.store.delete(token);
            }
            catch (Exception exception) {
                // empty catch block
            }
            return null;
        }
        return info;
    }

    public TokenInfo requireValid(String authHeader) {
        String token = authHeader != null && authHeader.startsWith("Bearer ") ? authHeader.substring(7) : null;
        TokenInfo info = this.validate(token);
        if (info == null) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.UNAUTHORIZED, "\u672a\u767b\u5f55\u6216 token \u5df2\u8fc7\u671f");
        }
        return info;
    }

    public void revokeAllForUser(String uid) {
        try {
            this.store.revokeAllForUser(uid);
        }
        catch (Exception e) {
            log.warn("\u6309\u7528\u6237\u540a\u9500 token \u5931\u8d25 uid={}\uff1a{}", uid, e.getMessage());
        }
    }

    public long ttlSeconds() {
        return this.ttlSeconds;
    }
}

