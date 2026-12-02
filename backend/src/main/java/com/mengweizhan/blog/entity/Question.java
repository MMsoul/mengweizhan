/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Question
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
@Table(name="questions")
public class Question {
    @Id
    @Column(length=32)
    public String uid;
    @Column(insertable=false, updatable=false)
    public Integer oid;
    public String title;
    public String content;
    public Long reply_count = 0L;
    @Column(length=32)
    public String user_uid;
    public LocalDateTime create_time;
    public LocalDateTime update_time;
    public Integer status = 1;
}

