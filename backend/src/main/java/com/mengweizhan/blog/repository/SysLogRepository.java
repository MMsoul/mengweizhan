/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.SysLog
 *  com.mengweizhan.blog.repository.SysLogRepository
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.SysLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SysLogRepository
extends JpaRepository<SysLog, String> {
    @Query(value="SELECT l FROM SysLog l ORDER BY l.create_time DESC")
    public Page<SysLog> findAllOrdered(Pageable var1);
}

