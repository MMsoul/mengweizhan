/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Picture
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
@Table(name="pictures")
public class Picture {
    @Id
    @Column(length=32)
    public String uid;
    public String url;
    public String pic_name;
    @Column(length=32)
    public String file_uid;
    @Column(name="picture_sort_uid", length=32)
    public String sort_uid;
    public Integer status = 1;
    public LocalDateTime create_time;
    public LocalDateTime update_time;
}

