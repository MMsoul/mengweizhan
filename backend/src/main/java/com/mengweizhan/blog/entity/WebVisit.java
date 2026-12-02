/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.WebVisit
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
@Table(name="web_visits")
public class WebVisit {
    @Id
    @Column(length=32)
    public String uid;
    public String user_uid;
    public String ip;
    public String behavior;
    public String module_uid;
    public String other_data;
    public Integer status = 1;
    public LocalDateTime create_time;
    public LocalDateTime update_time;
    public String os;
    public String browser;
    public String ip_source;
    public String biz_type;
}

