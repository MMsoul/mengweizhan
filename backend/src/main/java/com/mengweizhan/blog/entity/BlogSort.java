/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.BlogSort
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

@Entity
@Table(name="blog_sorts")
public class BlogSort {
    @Id
    @Column(length=32)
    public String uid;
    public String sort_name;
    public String content;
    public Integer status = 1;
    public Integer sort = 0;
    public Long click_count = 0L;
}

