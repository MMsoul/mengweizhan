/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.BlogDetail
 *  com.mengweizhan.blog.entity.Blog
 */
package com.mengweizhan.blog.dto;

import com.mengweizhan.blog.entity.Blog;
import java.time.LocalDateTime;

/*
 * Exception performing whole class analysis ignored.
 */
public record BlogDetail(Integer oid, String uid, String title, String summary, String content, String tag_uids, Long click_count, Long collect_count, String file_uid, Integer status, LocalDateTime create_time, LocalDateTime update_time, String author, String blog_sort_uid, Integer is_original, Integer level, Integer is_publish, Integer open_comment, Integer type, String outside_link, Long praise_count, Long tread_count, Long comment_count, Long char_count, String cover_url) {


    public static BlogDetail from(Blog b) {
        return BlogDetail.from((Blog)b, null);
    }

    public static BlogDetail from(Blog b, String coverUrl) {
        return new BlogDetail(b.oid, b.uid, b.title, b.summary, b.content, b.tag_uids, b.click_count, b.collect_count, b.file_uid, b.status, b.create_time, b.update_time, b.author, b.blog_sort_uid, b.is_original, b.level, b.is_publish, b.open_comment, b.type, b.outside_link, b.praise_count, b.tread_count, b.comment_count, b.char_count, coverUrl);
    }

























}

