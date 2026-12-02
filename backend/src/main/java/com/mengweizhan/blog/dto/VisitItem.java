/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.VisitItem
 *  com.mengweizhan.blog.entity.WebVisit
 */
package com.mengweizhan.blog.dto;

import com.mengweizhan.blog.entity.WebVisit;
import java.time.LocalDateTime;

public record VisitItem(String uid, String user_uid, String ip, String behavior, String title, Integer status, LocalDateTime create_time, LocalDateTime update_time, String os, String browser, String ip_source, String biz_type) {


    public static VisitItem of(WebVisit v, String title) {
        return new VisitItem(v.uid, v.user_uid, v.ip, v.behavior, title, v.status, v.create_time, v.update_time, v.os, v.browser, v.ip_source, v.biz_type);
    }












}

