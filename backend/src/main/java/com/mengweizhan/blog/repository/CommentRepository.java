/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.Comment
 *  com.mengweizhan.blog.repository.CommentRepository
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Modifying
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.Comment;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CommentRepository
extends JpaRepository<Comment, String> {
    @Query(value="SELECT c FROM Comment c WHERE c.blog_oid = :blogOid AND c.status = :status ORDER BY c.create_time DESC")
    public List<Comment> findByBlogOidAndStatusOrderByCreateTimeDesc(@Param(value="blogOid") Integer var1, @Param(value="status") Integer var2);

    @Modifying
    @Query(value="DELETE FROM Comment c WHERE c.blog_oid = :blogOid")
    public void deleteByBlogOid(@Param(value="blogOid") Integer var1);

    @Query(value="SELECT c FROM Comment c WHERE (:blogOid IS NULL OR c.blog_oid = :blogOid) AND (:questionOid IS NULL OR c.question_oid = :questionOid) AND (:source IS NULL OR c.source = :source) ORDER BY c.create_time DESC, c.uid")
    public Page<Comment> findAdmin(@Param(value="blogOid") Integer var1, @Param(value="questionOid") Integer var2, @Param(value="source") String var3, Pageable var4);

    @Modifying
    @Query(value="DELETE FROM Comment c WHERE c.question_oid = :oid OR c.question_uid = :uid")
    public void deleteByQuestion(@Param(value="oid") Integer var1, @Param(value="uid") String var2);

    @Query(value="SELECT COUNT(c) FROM Comment c WHERE c.blog_oid = :blogOid")
    public long countByBlogOid(@Param(value="blogOid") Integer var1);

    @Query(value="SELECT COUNT(c) FROM Comment c WHERE c.question_oid = :questionOid")
    public long countByQuestionOid(@Param(value="questionOid") Integer var1);

    @Query(value="SELECT COUNT(c) FROM Comment c WHERE c.question_uid = :questionUid")
    public long countByQuestionUid(@Param(value="questionUid") String var1);

    @Query(value="SELECT c.question_uid, COUNT(c) FROM Comment c WHERE c.question_uid IS NOT NULL GROUP BY c.question_uid")
    public List<Object[]> countGroupedByQuestionUid();
}

