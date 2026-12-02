/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.SettingsResponse
 *  com.mengweizhan.blog.entity.BlogLink
 */
package com.mengweizhan.blog.dto;

import com.mengweizhan.blog.entity.BlogLink;
import java.util.List;

public record SettingsResponse(String site_name, String summary, String slogan, String about_me, String keyword, String author, String record_num, String email, String github, String gitee, List<BlogLink> links) {












}

