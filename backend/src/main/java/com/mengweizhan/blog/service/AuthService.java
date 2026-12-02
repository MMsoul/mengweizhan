/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.LoginRequest
 *  com.mengweizhan.blog.dto.LoginResponse
 *  com.mengweizhan.blog.dto.LoginResponse$UserInfo
 *  com.mengweizhan.blog.entity.User
 *  com.mengweizhan.blog.repository.UserRepository
 *  com.mengweizhan.blog.service.AuthService
 *  com.mengweizhan.blog.service.AuthService$AuthException
 *  com.mengweizhan.blog.service.TokenService
 *  com.mengweizhan.blog.service.TokenService$TokenInfo
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 *  org.springframework.web.server.ResponseStatusException
 */
package com.mengweizhan.blog.service;

import com.mengweizhan.blog.dto.LoginRequest;
import com.mengweizhan.blog.dto.LoginResponse;
import com.mengweizhan.blog.entity.User;
import com.mengweizhan.blog.repository.UserRepository;
import com.mengweizhan.blog.service.AuthService;
import com.mengweizhan.blog.service.TokenService;
import java.security.SecureRandom;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/*
 * Exception performing whole class analysis ignored.
 */
@Service
public class AuthService {
    public static class AuthException extends RuntimeException {
        public final String code;
        public final int httpStatus;

        public AuthException(String message, String code, int httpStatus) {
            super(message);
            this.code = code;
            this.httpStatus = httpStatus;
        }
    }

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String TEMP_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private final UserRepository users;
    private final TokenService tokens;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository users, TokenService tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    public String hashPassword(String rawPassword) {
        return this.encoder.encode((CharSequence)rawPassword);
    }

    public String requireUid(String authHeader) {
        return this.tokens.requireValid(authHeader).uid();
    }

    public TokenService.TokenInfo requireInfo(String authHeader) {
        return this.tokens.requireValid(authHeader);
    }

    public static boolean isLegacyHash(String hash) {
        return hash == null || hash.isBlank() || !hash.startsWith("$2a$") && !hash.startsWith("$2b$") && !hash.startsWith("$2y$");
    }

    @Transactional
    public String resetPassword(String adminUid, String targetUid) {
        User user = (User)this.users.findById(targetUid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u7528\u6237\u4e0d\u5b58\u5728"));
        StringBuilder temp = new StringBuilder(10);
        for (int i = 0; i < 10; ++i) {
            temp.append("ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789".charAt(RANDOM.nextInt("ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789".length())));
        }
        String tempPassword = temp.toString();
        user.password_hash = this.encoder.encode((CharSequence)tempPassword);
        user.password_algo = "bcrypt";
        this.users.save(user);
        this.tokens.revokeAllForUser(targetUid);
        log.info("\u7ba1\u7406\u5458\u91cd\u7f6e\u5bc6\u7801 admin={} target={}", adminUid, targetUid);
        return tempPassword;
    }

    @Transactional
    public void changePassword(String uid, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u65b0\u5bc6\u7801\u957f\u5ea6\u81f3\u5c11 6 \u4f4d");
        }
        User user = (User)this.users.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u7528\u6237\u4e0d\u5b58\u5728"));
        if (AuthService.isLegacyHash((String)user.password_hash)) {
            throw new AuthException("\u65e7\u5bc6\u7801\u54c8\u5e0c\u4e0d\u517c\u5bb9\uff0c\u8bf7\u8054\u7cfb\u7ba1\u7406\u5458\u91cd\u7f6e\u5bc6\u7801", "PASSWORD_RESET_REQUIRED", 401);
        }
        if (oldPassword == null || !this.encoder.matches((CharSequence)oldPassword, user.password_hash)) {
            throw new AuthException("\u65e7\u5bc6\u7801\u4e0d\u6b63\u786e", "BAD_CREDENTIALS", 401);
        }
        user.password_hash = this.encoder.encode((CharSequence)newPassword);
        user.password_algo = "bcrypt";
        this.users.save(user);
        this.tokens.revokeAllForUser(uid);
        log.info("\u7528\u6237\u4fee\u6539\u5bc6\u7801 uid={}", uid);
    }

    public LoginResponse login(LoginRequest req) {
        if (req == null || req.username() == null || req.username().isBlank() || req.password() == null || req.password().isBlank()) {
            throw new AuthException("\u7528\u6237\u540d\u6216\u5bc6\u7801\u4e0d\u80fd\u4e3a\u7a7a", "BAD_CREDENTIALS", 401);
        }
        List<User> candidates = this.users.findByUsername(req.username().trim());
        if (candidates.isEmpty()) {
            throw new AuthException("\u7528\u6237\u540d\u6216\u5bc6\u7801\u9519\u8bef", "BAD_CREDENTIALS", 401);
        }
        boolean anyBcryptMismatch = false;
        boolean anyResetRequired = false;
        String resetMessage = "\u65e7\u5bc6\u7801\u54c8\u5e0c\u4e0d\u517c\u5bb9\uff0c\u8bf7\u5148\u91cd\u7f6e\u5bc6\u7801";
        boolean anyDisabled = false;
        for (User user : candidates) {
            if (user.status != null && user.status != 1) {
                anyDisabled = true;
                continue;
            }
            String hash = user.password_hash;
            if (hash == null || hash.isBlank()) {
                anyResetRequired = true;
                resetMessage = "\u8d26\u53f7\u672a\u8bbe\u7f6e\u5bc6\u7801\uff0c\u8bf7\u5148\u91cd\u7f6e\u5bc6\u7801";
                continue;
            }
            if (!(hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"))) {
                anyResetRequired = true;
                continue;
            }
            if (this.encoder.matches((CharSequence)req.password(), hash)) {
                String token = this.tokens.issue(user.uid, user.username);
                return new LoginResponse(token, "Bearer", this.tokens.ttlSeconds(), new LoginResponse.UserInfo(user.uid, user.username, user.nick_name));
            }
            anyBcryptMismatch = true;
        }
        if (anyBcryptMismatch) {
            throw new AuthException("\u7528\u6237\u540d\u6216\u5bc6\u7801\u9519\u8bef", "BAD_CREDENTIALS", 401);
        }
        if (anyResetRequired) {
            throw new AuthException(resetMessage, "PASSWORD_RESET_REQUIRED", 401);
        }
        if (anyDisabled) {
            throw new AuthException("\u8d26\u53f7\u5df2\u88ab\u7981\u7528", "ACCOUNT_DISABLED", 403);
        }
        throw new AuthException("\u7528\u6237\u540d\u6216\u5bc6\u7801\u9519\u8bef", "BAD_CREDENTIALS", 401);
    }
}

