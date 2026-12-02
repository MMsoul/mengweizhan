/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.BlogSort
 *  com.mengweizhan.blog.repository.BlogSortRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.BlogSort;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogSortRepository
extends JpaRepository<BlogSort, String> {
    public List<BlogSort> findByStatusOrderBySortAsc(Integer var1);
}

