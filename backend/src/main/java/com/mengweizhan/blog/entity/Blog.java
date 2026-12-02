/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Blog
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.Lob
 *  jakarta.persistence.Table
 */
package com.mengweizhan.blog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name="blogs")
public class Blog {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Integer oid;
    @Column(length=32)
    public String uid;
    public String title;
    public String summary;
    @Lob
    public String content;
    @Column(length=255)
    public String tag_uids;
    public Long click_count = 0L;
    public Long collect_count = 0L;
    @Column(length=32)
    public String file_uid;
    public Integer status = 1;
    public LocalDateTime create_time;
    public LocalDateTime update_time;
    @Column(length=32)
    public String admin_uid;
    public Integer is_original = 1;
    public String author;
    @Column(length=32)
    public String blog_sort_uid;
    public Integer level = 0;
    public Integer is_publish = 1;
    public Integer sort = 0;
    public Integer open_comment = 1;
    public Integer type = 0;
    public String outside_link;
    @Column(length=32)
    public String user_uid;
    public Long praise_count = 0L;
    public Long tread_count = 0L;
    public Long comment_count = 0L;
    public Long char_count = 0L;
}

