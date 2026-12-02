/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Picture
 *  com.mengweizhan.blog.repository.PictureRepository
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.Picture;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PictureRepository
extends JpaRepository<Picture, String> {
    @Query(value="SELECT p FROM Picture p WHERE (:sortUid IS NULL OR p.sort_uid = :sortUid) ORDER BY p.create_time DESC, p.uid")
    public Page<Picture> findAdmin(@Param(value="sortUid") String var1, Pageable var2);

    @Query(value="SELECT COUNT(p) FROM Picture p WHERE p.sort_uid = :sortUid")
    public long countBySortUid(@Param(value="sortUid") String var1);
}

