/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.config.RequestIp
 *  com.mengweizhan.blog.service.AuthService$AuthException
 *  com.mengweizhan.blog.service.LoginGuard
 *  jakarta.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.data.redis.core.StringRedisTemplate
 *  org.springframework.stereotype.Service
 */
package com.mengweizhan.blog.service;

import com.mengweizhan.blog.config.RequestIp;
import com.mengweizhan.blog.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/*
 * Exception performing whole class analysis ignored.
 */
@Service
public class LoginGuard {
    private static final Logger log = LoggerFactory.getLogger(LoginGuard.class);
    private static final String FAIL_KEY_PREFIX = "mwz:login:fail:";
    private final StringRedisTemplate redis;
    private final int maxAttempts;
    private final int lockMinutes;

    public LoginGuard(StringRedisTemplate redis, @Value(value="${app.login-max-attempts:5}") int maxAttempts, @Value(value="${app.login-lock-minutes:30}") int lockMinutes) {
        this.redis = redis;
        this.maxAttempts = maxAttempts;
        this.lockMinutes = lockMinutes;
    }

    public static String fingerprint(HttpServletRequest request) {
        String cid = request.getHeader("X-Client-Id");
        if (cid != null && !cid.isBlank() && cid.length() <= 128 && cid.matches("[A-Za-z0-9_-]+")) {
            return "cid:" + cid.trim();
        }
        String ua = LoginGuard.nullToEmpty((String)request.getHeader("User-Agent"));
        String lang = LoginGuard.nullToEmpty((String)request.getHeader("Accept-Language"));
        return "ua:" + LoginGuard.sha256Hex((String)(ua + "|" + lang));
    }

    public static String keyHash(HttpServletRequest request) {
        return LoginGuard.sha256Hex((String)(RequestIp.resolve((HttpServletRequest)request) + "|" + LoginGuard.fingerprint((HttpServletRequest)request)));
    }

    public void checkAllowed(String keyHash) {
        Long count = this.readCount(keyHash);
        if (count != null && count >= (long)this.maxAttempts) {
            throw new AuthService.AuthException("\u767b\u5f55\u5c1d\u8bd5\u8fc7\u591a\uff0c\u8bf730\u5206\u949f\u540e\u518d\u8bd5", "TOO_MANY_ATTEMPTS", 429);
        }
    }

    public void recordFailure(String keyHash) {
        try {
            String key = "mwz:login:fail:" + keyHash;
            this.redis.opsForValue().increment(key);
            this.redis.expire(key, Duration.ofMinutes(this.lockMinutes));
        }
        catch (Exception e) {
            log.warn("\u767b\u5f55\u5931\u8d25\u8ba1\u6570\u5199\u5165 Redis \u5931\u8d25\uff0c\u6309\u4e0d\u9650\u6d41\u5904\u7406\uff1a{}", e.getMessage());
        }
    }

    public void recordSuccess(String keyHash) {
        try {
            this.redis.delete(("mwz:login:fail:" + keyHash));
        }
        catch (Exception e) {
            log.warn("\u767b\u5f55\u5931\u8d25\u8ba1\u6570\u6e05\u7406\u5931\u8d25\uff1a{}", e.getMessage());
        }
    }

    private Long readCount(String keyHash) {
        try {
            String v = (String)this.redis.opsForValue().get(("mwz:login:fail:" + keyHash));
            return v == null ? null : Long.valueOf(Long.parseLong(v));
        }
        catch (Exception e) {
            log.warn("\u767b\u5f55\u9650\u6d41\u8bfb\u53d6 Redis \u5931\u8d25\uff0c\u6309\u4e0d\u9650\u6d41\u5904\u7406\uff1a{}", e.getMessage());
            return null;
        }
    }

    static String sha256Hex(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        }
        catch (Exception e) {
            throw new IllegalStateException("SHA-256 \u4e0d\u53ef\u7528", e);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}

