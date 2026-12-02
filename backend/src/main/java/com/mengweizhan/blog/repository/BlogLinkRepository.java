/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.BlogLink
 *  com.mengweizhan.blog.repository.BlogLinkRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.BlogLink;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BlogLinkRepository
extends JpaRepository<BlogLink, String> {
    @Query(value="SELECT l FROM BlogLink l WHERE l.link_status = 1 AND l.status = 1 ORDER BY l.sort ASC, l.create_time ASC, l.uid")
    public List<BlogLink> findApprovedOrdered();

    @Query(value="SELECT l FROM BlogLink l ORDER BY l.sort ASC, l.create_time ASC, l.uid")
    public List<BlogLink> findAllOrdered();
}

