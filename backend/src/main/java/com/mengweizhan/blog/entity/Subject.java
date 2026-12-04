/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Subject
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
import jakarta.persistence.Transient;

@Entity
@Table(name="subjects")
public class Subject {
    @Id
    @Column(length=32)
    public String uid;
    public String subject_name;
    public String summary;
    @Column(length=32)
    public String file_uid;
    public Long click_count = 0L;
    public Long collect_count = 0L;
    // 非持久化：列表返回的已发布文章篇数（前端专栏列表页展示用，缺失时前端显示“—”）
    @Transient
    public Long itemsCount = 0L;
    public Integer status = 1;
    public Integer sort = 0;
    public String author;
    public String content;
}

