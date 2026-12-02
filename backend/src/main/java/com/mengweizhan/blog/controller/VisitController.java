/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.config.RequestIp
 *  com.mengweizhan.blog.controller.VisitController
 *  com.mengweizhan.blog.dto.VisitRequest
 *  com.mengweizhan.blog.service.AuditService
 *  com.mengweizhan.blog.service.TokenService
 *  com.mengweizhan.blog.service.TokenService$TokenInfo
 *  jakarta.servlet.http.HttpServletRequest
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mengweizhan.blog.controller;

import com.mengweizhan.blog.config.RequestIp;
import com.mengweizhan.blog.dto.VisitRequest;
import com.mengweizhan.blog.service.AuditService;
import com.mengweizhan.blog.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VisitController {
    private final AuditService audit;
    private final TokenService tokens;

    public VisitController(AuditService audit, TokenService tokens) {
        this.audit = audit;
        this.tokens = tokens;
    }

    @PostMapping(value={"/api/visit"})
    public ResponseEntity<Void> visit(@RequestBody(required=false) VisitRequest req, HttpServletRequest request) {
        String path = req == null || req.path() == null || req.path().isBlank() ? "/" : req.path().trim();
        String uid = null;
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                TokenService.TokenInfo info = this.tokens.validate(auth.substring(7));
                if (info != null) {
                    uid = info.uid();
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        this.audit.logVisit(RequestIp.resolve((HttpServletRequest)request), path, RequestIp.userAgent((HttpServletRequest)request), uid);
        return ResponseEntity.noContent().build();
    }
}

