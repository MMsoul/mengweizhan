/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.WebConfig
 *  jakarta.persistence.Entity
 *  jakarta.persistence.Id
 *  jakarta.persistence.Lob
 *  jakarta.persistence.Table
 */
package com.mengweizhan.blog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name="web_config")
public class WebConfig {
    @Id
    public Integer id;
    public String site_name;
    public String summary;
    public String slogan;
    @Lob
    public String about_me;
    public String keyword;
    public String author;
    public String record_num;
    public String email;
    public String github;
    public String gitee;
    public LocalDateTime update_time;
}

