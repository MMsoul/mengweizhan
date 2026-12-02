/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.config.RequestIp
 *  com.mengweizhan.blog.controller.AuthController
 *  com.mengweizhan.blog.dto.ChangePasswordRequest
 *  com.mengweizhan.blog.dto.LoginRequest
 *  com.mengweizhan.blog.dto.LoginResponse
 *  com.mengweizhan.blog.service.AuditService
 *  com.mengweizhan.blog.service.AuthService
 *  com.mengweizhan.blog.service.AuthService$AuthException
 *  com.mengweizhan.blog.service.LoginGuard
 *  com.mengweizhan.blog.service.TokenService$TokenInfo
 *  jakarta.servlet.http.HttpServletRequest
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mengweizhan.blog.controller;

import com.mengweizhan.blog.config.RequestIp;
import com.mengweizhan.blog.dto.ChangePasswordRequest;
import com.mengweizhan.blog.dto.LoginRequest;
import com.mengweizhan.blog.dto.LoginResponse;
import com.mengweizhan.blog.service.AuditService;
import com.mengweizhan.blog.service.AuthService;
import com.mengweizhan.blog.service.LoginGuard;
import com.mengweizhan.blog.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/auth"})
public class AuthController {
    private final AuthService auth;
    private final LoginGuard guard;
    private final AuditService audit;

    public AuthController(AuthService auth, LoginGuard guard, AuditService audit) {
        this.auth = auth;
        this.guard = guard;
        this.audit = audit;
    }

    @PostMapping(value={"/login"})
    public LoginResponse login(@RequestBody LoginRequest req, HttpServletRequest request) {
        String keyHash = LoginGuard.keyHash((HttpServletRequest)request);
        this.guard.checkAllowed(keyHash);
        String username = req == null || req.username() == null ? "" : req.username().trim();
        String ip = RequestIp.resolve((HttpServletRequest)request);
        try {
            LoginResponse resp = this.auth.login(req);
            this.guard.recordSuccess(keyHash);
            String uid = resp.user() == null ? null : resp.user().uid();
            this.audit.logLogin(username, uid, ip, true);
            return resp;
        }
        catch (AuthService.AuthException e) {
            this.guard.recordFailure(keyHash);
            this.audit.logLogin(username, null, ip, false);
            throw e;
        }
    }

    @PostMapping(value={"/change-password"})
    public ResponseEntity<Void> changePassword(@RequestBody ChangePasswordRequest req, @RequestHeader(value="Authorization", required=false) String authHeader, HttpServletRequest request) {
        TokenService.TokenInfo info = this.auth.requireInfo(authHeader);
        this.auth.changePassword(info.uid(), req == null ? null : req.old_password(), req == null ? null : req.new_password());
        this.audit.logOp(info.username(), info.uid(), RequestIp.resolve((HttpServletRequest)request), "/api/auth/change-password", "AUTH", "AuthController", "POST", "PASSWORD_CHANGE", true);
        return ResponseEntity.noContent().build();
    }
}

