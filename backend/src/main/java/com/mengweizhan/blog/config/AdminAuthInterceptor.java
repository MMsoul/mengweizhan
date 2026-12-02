/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.config.AdminAuthInterceptor
 *  com.mengweizhan.blog.service.TokenService
 *  com.mengweizhan.blog.service.TokenService$TokenInfo
 *  jakarta.servlet.http.HttpServletRequest
 *  jakarta.servlet.http.HttpServletResponse
 *  org.springframework.stereotype.Component
 *  org.springframework.web.servlet.HandlerInterceptor
 */
package com.mengweizhan.blog.config;

import com.mengweizhan.blog.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor
implements HandlerInterceptor {
    public static final String ATTR_ADMIN_UID = "adminUid";
    public static final String ATTR_ADMIN_USERNAME = "adminUsername";
    private final TokenService tokens;

    public AdminAuthInterceptor(TokenService tokens) {
        this.tokens = tokens;
    }

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        String token = auth != null && auth.startsWith("Bearer ") ? auth.substring(7) : null;
        TokenService.TokenInfo info = this.tokens.validate(token);
        if (info == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            try {
                response.getWriter().write("{\"code\":\"UNAUTHORIZED\",\"message\":\"\u672a\u767b\u5f55\u6216 token \u5df2\u8fc7\u671f\"}");
            }
            catch (Exception exception) {
                // empty catch block
            }
            return false;
        }
        request.setAttribute(ATTR_ADMIN_UID, info.uid());
        request.setAttribute(ATTR_ADMIN_USERNAME, info.username());
        return true;
    }
}

