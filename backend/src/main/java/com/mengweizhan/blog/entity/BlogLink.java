/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.BlogLink
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.Id
 *  jakarta.persistence.Table
 */
package com.mengweizhan.blog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name="blog_links")
public class BlogLink {
    @Id
    @Column(length=32)
    public String uid;
    public String title;
    public String summary;
    public String url;
    public Integer click_count = 0;
    public Integer status = 1;
    public Integer sort = 0;
    public Integer link_status = 1;
    public LocalDateTime create_time;
    public LocalDateTime update_time;
}

