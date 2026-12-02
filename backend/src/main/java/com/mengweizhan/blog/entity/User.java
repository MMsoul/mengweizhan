/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.User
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
@Table(name="users")
public class User {
    @Id
    @Column(length=32)
    public String uid;
    @Column(name="user_name", length=64)
    public String username;
    public String nick_name;
    public String password_hash;
    public String password_algo;
    public String email;
    public String mobile;
    public String avatar;
    public Integer status = 1;
    public String source;
    public LocalDateTime create_time;
}

