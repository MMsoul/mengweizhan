/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.SysLog
 *  com.mengweizhan.blog.entity.WebVisit
 *  com.mengweizhan.blog.repository.SysLogRepository
 *  com.mengweizhan.blog.repository.WebVisitRepository
 *  com.mengweizhan.blog.service.AuditService
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Service
 */
package com.mengweizhan.blog.service;

import com.mengweizhan.blog.entity.SysLog;
import com.mengweizhan.blog.entity.WebVisit;
import com.mengweizhan.blog.repository.SysLogRepository;
import com.mengweizhan.blog.repository.WebVisitRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/*
 * Exception performing whole class analysis ignored.
 */
@Service
public class AuditService {
    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private final WebVisitRepository visits;
    private final SysLogRepository sysLogs;

    public AuditService(WebVisitRepository visits, SysLogRepository sysLogs) {
        this.visits = visits;
        this.sysLogs = sysLogs;
    }

    private static String uid32() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static String trunc(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() <= max ? s : s.substring(0, max);
    }

    public void logVisit(String ip, String path, String userAgent, String userUid) {
        try {
            LocalDateTime now;
            WebVisit v = new WebVisit();
            v.uid = AuditService.uid32();
            v.user_uid = userUid;
            v.ip = AuditService.trunc((String)ip, (int)255);
            v.behavior = AuditService.trunc((String)(path == null || path.isBlank() ? "/" : path.trim()), (int)255);
            v.status = 1;
            v.create_time = now = LocalDateTime.now();
            v.update_time = now;
            v.os = AuditService.parseOs((String)userAgent);
            v.browser = AuditService.parseBrowser((String)userAgent);
            this.visits.save(v);
        }
        catch (Exception e) {
            log.warn("\u8bbf\u95ee\u8bb0\u5f55\u5199\u5165\u5931\u8d25\uff1a{}", e.getMessage());
        }
    }

    public void logOp(String username, String adminUid, String ip, String url, String type, String classPath, String method, String operation, boolean success) {
        try {
            LocalDateTime now;
            SysLog l = new SysLog();
            l.uid = AuditService.uid32();
            l.user_name = username == null || username.isBlank() ? "anonymous" : AuditService.trunc((String)username, (int)255);
            l.admin_uid = adminUid;
            l.ip = AuditService.trunc((String)ip, (int)50);
            l.url = AuditService.trunc((String)url, (int)255);
            l.type = AuditService.trunc((String)type, (int)32);
            l.class_path = AuditService.trunc((String)classPath, (int)255);
            l.method = AuditService.trunc((String)method, (int)32);
            l.params = null;
            l.operation = AuditService.trunc((String)operation, (int)32);
            l.status = success ? 1 : 0;
            l.create_time = now = LocalDateTime.now();
            l.update_time = now;
            l.spend_time = 0;
            this.sysLogs.save(l);
        }
        catch (Exception e) {
            log.warn("\u64cd\u4f5c\u65e5\u5fd7\u5199\u5165\u5931\u8d25\uff1a{}", e.getMessage());
        }
    }

    public void logLogin(String username, String uid, String ip, boolean success) {
        this.logOp(username, uid, ip, "/api/auth/login", "LOGIN", "AuthController", "POST", success ? "LOGIN" : "LOGIN_FAIL", success);
    }

    private static String parseOs(String ua) {
        if (ua == null) {
            return "Other";
        }
        String u = ua.toLowerCase();
        if (u.contains("windows")) {
            return "Windows";
        }
        if (u.contains("mac os")) {
            return "macOS";
        }
        if (u.contains("android")) {
            return "Android";
        }
        if (u.contains("iphone") || u.contains("ipad")) {
            return "iOS";
        }
        if (u.contains("linux")) {
            return "Linux";
        }
        return "Other";
    }

    private static String parseBrowser(String ua) {
        if (ua == null) {
            return "Other";
        }
        String u = ua.toLowerCase();
        if (u.contains("edg/") || u.contains("edge/")) {
            return "Edge";
        }
        if (u.contains("chrome/") && !u.contains("edg/")) {
            return "Chrome";
        }
        if (u.contains("firefox/")) {
            return "Firefox";
        }
        if (u.contains("safari/") && !u.contains("chrome/")) {
            return "Safari";
        }
        return "Other";
    }
}

