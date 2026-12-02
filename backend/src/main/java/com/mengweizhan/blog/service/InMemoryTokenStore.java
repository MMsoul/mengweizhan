/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.service.InMemoryTokenStore
 *  com.mengweizhan.blog.service.TokenService$TokenInfo
 *  com.mengweizhan.blog.service.TokenStore
 *  org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
 *  org.springframework.stereotype.Service
 */
package com.mengweizhan.blog.service;

import com.mengweizhan.blog.service.TokenService;
import com.mengweizhan.blog.service.TokenStore;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name={"app.token-store"}, havingValue="memory")
public class InMemoryTokenStore
implements TokenStore {
    private final Map<String, TokenService.TokenInfo> tokens = new ConcurrentHashMap();

    public void store(String token, TokenService.TokenInfo info, Duration ttl) {
        this.tokens.put(token, info);
    }

    public TokenService.TokenInfo load(String token) {
        TokenService.TokenInfo info = (TokenService.TokenInfo)this.tokens.get(token);
        if (info == null) {
            return null;
        }
        if (Instant.now().isAfter(info.expiresAt())) {
            this.tokens.remove(token);
            return null;
        }
        return info;
    }

    public void delete(String token) {
        this.tokens.remove(token);
    }

    public void revokeAllForUser(String uid) {
        this.tokens.entrySet().removeIf(e -> uid.equals(((TokenService.TokenInfo)e.getValue()).uid()));
    }
}

