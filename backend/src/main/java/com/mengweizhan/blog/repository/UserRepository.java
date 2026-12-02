/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.User
 *  com.mengweizhan.blog.repository.UserRepository
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.User;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository
extends JpaRepository<User, String> {
    public List<User> findByUsername(String var1);

    @Query(value="SELECT u FROM User u WHERE (:keyword IS NULL OR u.username LIKE CONCAT('%', :keyword, '%') OR u.nick_name LIKE CONCAT('%', :keyword, '%')) ORDER BY u.create_time DESC, u.uid")
    public Page<User> searchAdmin(@Param(value="keyword") String var1, Pageable var2);
}

