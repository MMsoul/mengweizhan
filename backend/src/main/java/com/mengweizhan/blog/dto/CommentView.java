/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.CommentView
 */
package com.mengweizhan.blog.dto;

import java.time.LocalDateTime;

public record CommentView(String uid, Integer blog_oid, Integer question_oid, String user_uid, String userName, String content, LocalDateTime create_time, Integer status) {









}

