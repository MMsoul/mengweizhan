/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.BlogListItem
 *  com.mengweizhan.blog.entity.Blog
 */
package com.mengweizhan.blog.dto;

import com.mengweizhan.blog.entity.Blog;
import java.time.LocalDateTime;

/*
 * Exception performing whole class analysis ignored.
 */
public record BlogListItem(Integer oid, String uid, String title, String summary, String tag_uids, Long click_count, Long collect_count, String file_uid, Integer status, LocalDateTime create_time, LocalDateTime update_time, String author, String blog_sort_uid, Integer is_original, Long praise_count, Long comment_count, String cover_url) {

    public BlogListItem(Integer oid, String uid, String title, String summary, String tag_uids, Long click_count, Long collect_count, String file_uid, Integer status, LocalDateTime create_time, LocalDateTime update_time, String author, String blog_sort_uid, Integer is_original, Long praise_count, Long comment_count) {
        this(oid, uid, title, summary, tag_uids, click_count, collect_count, file_uid, status, create_time, update_time, author, blog_sort_uid, is_original, praise_count, comment_count, null);
    }

    public BlogListItem withCoverUrl(String coverUrl) {
        return new BlogListItem(oid, uid, title, summary, tag_uids, click_count, collect_count, file_uid, status, create_time, update_time, author, blog_sort_uid, is_original, praise_count, comment_count, coverUrl);
    }

    public static BlogListItem from(Blog b) {
        return BlogListItem.from((Blog)b, null);
    }

    public static BlogListItem from(Blog b, String coverUrl) {
        return new BlogListItem(b.oid, b.uid, b.title, b.summary, b.tag_uids, b.click_count, b.collect_count, b.file_uid, b.status, b.create_time, b.update_time, b.author, b.blog_sort_uid, b.is_original, b.praise_count, b.comment_count, coverUrl);
    }

















}

