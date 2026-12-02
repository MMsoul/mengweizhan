/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Comment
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
@Table(name="comments")
public class Comment {
    @Id
    @Column(length=32)
    public String uid;
    public Integer blog_oid;
    public Integer question_oid;
    @Column(length=32)
    public String question_uid;
    @Column(length=32)
    public String source;
    @Column(length=32)
    public String user_uid;
    public String content;
    public LocalDateTime create_time;
    public Integer status = 1;
}

