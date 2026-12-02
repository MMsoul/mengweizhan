/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.config.AdminAuditInterceptor
 *  com.mengweizhan.blog.config.RequestIp
 *  com.mengweizhan.blog.service.AuditService
 *  jakarta.servlet.http.HttpServletRequest
 *  jakarta.servlet.http.HttpServletResponse
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Component
 *  org.springframework.web.method.HandlerMethod
 *  org.springframework.web.servlet.HandlerInterceptor
 */
package com.mengweizhan.blog.config;

import com.mengweizhan.blog.config.RequestIp;
import com.mengweizhan.blog.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/*
 * Exception performing whole class analysis ignored.
 */
@Component
public class AdminAuditInterceptor
implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(AdminAuditInterceptor.class);
    private final AuditService audit;

    public AdminAuditInterceptor(AuditService audit) {
        this.audit = audit;
    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method)) {
            return;
        }
        try {
            String object;
            String uri = request.getRequestURI();
            String uid = (String)request.getAttribute("adminUid");
            String username = (String)request.getAttribute("adminUsername");
            if (handler instanceof HandlerMethod) {
                HandlerMethod hm = (HandlerMethod)handler;
                object = hm.getBeanType().getSimpleName() + "#" + hm.getMethod().getName();
            } else {
                object = "";
            }
            String handlerName = object;
            boolean success = response.getStatus() < 400;
            this.audit.logOp(username, uid, RequestIp.resolve((HttpServletRequest)request), uri, "ADMIN", handlerName, method, AdminAuditInterceptor.deriveOp((String)method, (String)uri), success);
        }
        catch (Exception e) {
            log.warn("\u540e\u53f0\u64cd\u4f5c\u5ba1\u8ba1\u5931\u8d25\uff1a{}", e.getMessage());
        }
    }

    static String deriveOp(String method, String uri) {
        String base;
        String res;
        String p = uri.startsWith("/api/admin/") ? uri.substring("/api/admin/".length()) : uri;
        String[] seg = p.split("/");
        String string = res = seg.length > 0 ? seg[0] : "";
        if (p.contains("reset-password")) {
            return "USER_RESET_PASSWORD";
        }
        switch (res) {
            case "blogs": {
                base = "BLOG";
                break;
            }
            case "sorts": {
                base = "SORT";
                break;
            }
            case "tags": {
                base = "TAG";
                break;
            }
            case "subjects": {
                base = "SUBJECT";
                break;
            }
            case "comments": {
                base = "COMMENT";
                break;
            }
            case "questions": {
                base = "QUESTION";
                break;
            }
            case "pictures": {
                base = "PICTURE";
                break;
            }
            case "picture-sorts": {
                base = "PICTURE_SORT";
                break;
            }
            case "users": {
                base = "USER";
                break;
            }
            case "settings": {
                base = "SETTING";
                break;
            }
            case "links": {
                base = "LINK";
                break;
            }
            case "upload": {
                base = "UPLOAD";
                break;
            }
            default: {
                String string2 = base = "ADMIN";
            }
        }
        if (seg.length > 2 && "status".equals(seg[seg.length - 1])) {
            return base + "_STATUS";
        }
        return switch (method.toUpperCase()) {
            case "POST" -> base + "_CREATE";
            case "PUT", "PATCH" -> base + "_UPDATE";
            case "DELETE" -> base + "_DELETE";
            default -> base;
        };
    }
}

