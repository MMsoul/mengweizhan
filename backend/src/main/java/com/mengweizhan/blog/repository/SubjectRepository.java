/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Subject
 *  com.mengweizhan.blog.repository.SubjectRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.Subject;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository
extends JpaRepository<Subject, String> {
    public List<Subject> findByStatusOrderBySortAsc(Integer var1);
}

