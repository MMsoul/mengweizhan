/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.WebConfig
 *  com.mengweizhan.blog.repository.WebConfigRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.WebConfig;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebConfigRepository
extends JpaRepository<WebConfig, Integer> {
}

