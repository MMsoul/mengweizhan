/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.WebVisit
 *  com.mengweizhan.blog.repository.WebVisitRepository
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.WebVisit;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WebVisitRepository
extends JpaRepository<WebVisit, String> {
    @Query(value="SELECT v FROM WebVisit v ORDER BY v.create_time DESC")
    public Page<WebVisit> findAllOrdered(Pageable var1);

    @Query(value="SELECT COUNT(v) FROM WebVisit v WHERE v.create_time >= :from AND v.create_time < :to")
    public long countBetween(@Param(value="from") LocalDateTime var1, @Param(value="to") LocalDateTime var2);

    @Query(value="SELECT v FROM WebVisit v WHERE (:q IS NULL OR v.ip LIKE CONCAT('%', :q, '%') OR v.behavior LIKE CONCAT('%', :q, '%')) AND (:from IS NULL OR v.create_time >= :from) AND (:to IS NULL OR v.create_time < :to) AND (:includeAdmin = TRUE OR v.behavior IS NULL OR v.behavior NOT LIKE '/admin%') ORDER BY v.create_time DESC")
    public Page<WebVisit> findFiltered(@Param(value="q") String var1, @Param(value="from") LocalDateTime var2, @Param(value="to") LocalDateTime var3, @Param(value="includeAdmin") boolean var4, Pageable var5);

    @Query(value="SELECT COUNT(v) FROM WebVisit v WHERE (:q IS NULL OR v.ip LIKE CONCAT('%', :q, '%') OR v.behavior LIKE CONCAT('%', :q, '%')) AND (:from IS NULL OR v.create_time >= :from) AND (:to IS NULL OR v.create_time < :to) AND (:includeAdmin = TRUE OR v.behavior IS NULL OR v.behavior NOT LIKE '/admin%')")
    public long countFiltered(@Param(value="q") String var1, @Param(value="from") LocalDateTime var2, @Param(value="to") LocalDateTime var3, @Param(value="includeAdmin") boolean var4);

    @Query(value="SELECT COUNT(DISTINCT v.ip) FROM WebVisit v WHERE v.create_time >= :from AND v.create_time < :to AND (v.behavior IS NULL OR v.behavior NOT LIKE '/admin%')")
    public long countDistinctIpsNonAdmin(@Param(value="from") LocalDateTime var1, @Param(value="to") LocalDateTime var2);

    @Query(value="SELECT v.behavior, COUNT(v) FROM WebVisit v WHERE v.create_time >= :from AND v.create_time < :to AND v.behavior IS NOT NULL AND v.behavior <> '' AND v.behavior NOT LIKE '/admin%' GROUP BY v.behavior ORDER BY COUNT(v) DESC")
    public List<Object[]> topPaths(@Param(value="from") LocalDateTime var1, @Param(value="to") LocalDateTime var2, Pageable var3);
}

