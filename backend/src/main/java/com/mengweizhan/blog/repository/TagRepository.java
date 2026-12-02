/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Tag
 *  com.mengweizhan.blog.repository.TagRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.Tag;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository
extends JpaRepository<Tag, String> {
    public List<Tag> findByStatusOrderBySortAsc(Integer var1);
}

