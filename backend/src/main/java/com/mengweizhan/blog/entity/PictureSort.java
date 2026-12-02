/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.PictureSort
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
@Table(name="picture_sorts")
public class PictureSort {
    @Id
    @Column(length=32)
    public String uid;
    @Column(length=32)
    public String file_uid;
    public String name;
    public Integer status = 1;
    @Column(length=32)
    public String parent_uid;
    public Integer sort = 0;
    public Integer is_show = 0;
    public LocalDateTime create_time;
    public LocalDateTime update_time;
}

