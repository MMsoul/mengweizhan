/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.TopPage
 *  com.mengweizhan.blog.dto.VisitStats
 */
package com.mengweizhan.blog.dto;

import com.mengweizhan.blog.dto.TopPage;
import java.util.List;

public record VisitStats(long visits_today, long unique_ips_today, List<TopPage> top_pages) {




}

