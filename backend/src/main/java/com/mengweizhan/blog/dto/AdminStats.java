/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.AdminBlogItem
 *  com.mengweizhan.blog.dto.AdminCommentItem
 *  com.mengweizhan.blog.dto.AdminQuestionItem
 *  com.mengweizhan.blog.dto.AdminStats
 */
package com.mengweizhan.blog.dto;

import com.mengweizhan.blog.dto.AdminBlogItem;
import com.mengweizhan.blog.dto.AdminCommentItem;
import com.mengweizhan.blog.dto.AdminQuestionItem;
import java.util.List;

public record AdminStats(long blogs_total, long blogs_published, long blogs_draft, long comments, long questions, long users, long pictures, long visits_today, List<AdminBlogItem> recent_blogs, List<AdminCommentItem> recent_comments, List<AdminQuestionItem> recent_questions) {












}

