/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.SubjectItem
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
@Table(name="subject_items")
public class SubjectItem {
    @Id
    @Column(length=32)
    public String uid;
    @Column(length=32)
    public String subject_uid;
    @Column(length=32)
    public String blog_uid;
    public Integer sort = 0;
}

