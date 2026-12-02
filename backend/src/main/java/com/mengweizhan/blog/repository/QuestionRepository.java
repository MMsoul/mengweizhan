/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Question
 *  com.mengweizhan.blog.repository.QuestionRepository
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.Question;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuestionRepository
extends JpaRepository<Question, String> {
    @Query(value="SELECT q FROM Question q WHERE q.status = :status ORDER BY q.create_time DESC")
    public Page<Question> findByStatus(@Param(value="status") Integer var1, Pageable var2);

    @Query(value="SELECT q FROM Question q WHERE (:keyword IS NULL OR q.title LIKE CONCAT('%', :keyword, '%')) ORDER BY q.create_time DESC, q.uid")
    public Page<Question> findAdmin(@Param(value="keyword") String var1, Pageable var2);

    public Optional<Question> findByOid(Integer var1);
}

