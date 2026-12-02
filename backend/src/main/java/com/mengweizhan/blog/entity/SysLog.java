/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.SysLog
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.Id
 *  jakarta.persistence.Lob
 *  jakarta.persistence.Table
 */
package com.mengweizhan.blog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name="sys_logs")
public class SysLog {
    @Id
    @Column(length=32)
    public String uid;
    public String user_name;
    @Column(length=32)
    public String admin_uid;
    @Column(length=50)
    public String ip;
    public String url;
    public String type;
    public String class_path;
    public String method;
    @Lob
    public String params;
    public String operation;
    public Integer status = 1;
    public LocalDateTime create_time;
    public LocalDateTime update_time;
    public String ip_source;
    public Integer spend_time = 0;
}

