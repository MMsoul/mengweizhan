/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.PictureSort
 *  com.mengweizhan.blog.repository.PictureSortRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.PictureSort;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PictureSortRepository
extends JpaRepository<PictureSort, String> {
    @Query(value="SELECT s FROM PictureSort s ORDER BY s.sort ASC, s.create_time ASC, s.uid")
    public List<PictureSort> findAllOrdered();
}

