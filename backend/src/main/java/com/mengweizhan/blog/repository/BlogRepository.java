/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Blog
 *  com.mengweizhan.blog.repository.BlogRepository
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.Blog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BlogRepository
extends JpaRepository<Blog, Integer> {
    @Query(value="SELECT b FROM Blog b WHERE b.status = :status ORDER BY b.sort ASC, b.create_time DESC")
    public Page<Blog> findByStatus(@Param(value="status") Integer var1, Pageable var2);

    @Query(value="SELECT b FROM Blog b WHERE b.status = :status AND b.blog_sort_uid = :sortUid ORDER BY b.sort ASC, b.create_time DESC")
    public Page<Blog> findByStatusAndBlogSortUid(@Param(value="status") Integer var1, @Param(value="sortUid") String var2, Pageable var3);

    @Query(value="SELECT b FROM Blog b WHERE b.status = :status AND b.tag_uids LIKE %:tagUid% ORDER BY b.sort ASC, b.create_time DESC")
    public Page<Blog> findByStatusAndTagUid(@Param(value="status") Integer var1, @Param(value="tagUid") String var2, Pageable var3);

    @Query(value="SELECT b FROM Blog b WHERE b.status = :status AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%')) ORDER BY b.sort ASC, b.create_time DESC")
    public Page<Blog> findByStatusAndKeyword(@Param(value="status") Integer var1, @Param(value="keyword") String var2, Pageable var3);

    @Query(value="SELECT b FROM Blog b WHERE b.status = :status AND b.blog_sort_uid = :sortUid AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%')) ORDER BY b.sort ASC, b.create_time DESC")
    public Page<Blog> findByStatusAndBlogSortUidAndKeyword(@Param(value="status") Integer var1, @Param(value="sortUid") String var2, @Param(value="keyword") String var3, Pageable var4);

    @Query(value="SELECT b FROM Blog b WHERE b.status = :status AND b.tag_uids LIKE %:tagUid% AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%')) ORDER BY b.sort ASC, b.create_time DESC")
    public Page<Blog> findByStatusAndTagUidAndKeyword(@Param(value="status") Integer var1, @Param(value="tagUid") String var2, @Param(value="keyword") String var3, Pageable var4);

    @Query(value="SELECT b FROM Blog b WHERE (:status IS NULL OR b.status = :status) AND (:keyword IS NULL OR b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%')) ORDER BY b.create_time DESC")
    public Page<Blog> findAdmin(@Param(value="status") Integer var1, @Param(value="keyword") String var2, Pageable var3);

    @Query(value="SELECT COUNT(b) FROM Blog b WHERE b.blog_sort_uid = :sortUid")
    public long countBySortUid(@Param(value="sortUid") String var1);

    @Query(value="SELECT COUNT(b) FROM Blog b WHERE b.status = :status")
    public long countByStatus(@Param(value="status") Integer var1);

    @Query(value="SELECT b.tag_uids FROM Blog b WHERE b.tag_uids IS NOT NULL AND b.tag_uids <> ''")
    public List<String> findAllTagUids();

    public Optional<Blog> findByUid(String var1);
}

