/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.AdminBlogItem
 *  com.mengweizhan.blog.entity.Blog
 */
package com.mengweizhan.blog.dto;

import com.mengweizhan.blog.entity.Blog;
import java.time.LocalDateTime;
import java.util.List;

public record AdminBlogItem(Integer oid, String uid, String title, String summary, String tag_uids, List<String> tag_names, Long click_count, Long collect_count, String file_uid, Integer status, LocalDateTime create_time, LocalDateTime update_time, String author, String blog_sort_uid, String sort_name, Integer is_original, Long praise_count, Long comment_count, String cover_url) {


    public static AdminBlogItem from(Blog b, String sortName, List<String> tagNames, String coverUrl) {
        return new AdminBlogItem(b.oid, b.uid, b.title, b.summary, b.tag_uids, tagNames, b.click_count, b.collect_count, b.file_uid, b.status, b.create_time, b.update_time, b.author, b.blog_sort_uid, sortName, b.is_original, b.praise_count, b.comment_count, coverUrl);
    }



















}

