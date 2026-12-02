/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.config.RequestIp
 *  jakarta.servlet.http.HttpServletRequest
 */
package com.mengweizhan.blog.config;

import jakarta.servlet.http.HttpServletRequest;

public final class RequestIp {
    private RequestIp() {
    }

    public static String resolve(HttpServletRequest request) {
        String first;
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank() && !(first = xff.split(",")[0].trim()).isEmpty()) {
            return first;
        }
        String remote = request.getRemoteAddr();
        return remote == null ? "" : remote;
    }

    public static String userAgent(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua == null ? "" : ua;
    }
}

