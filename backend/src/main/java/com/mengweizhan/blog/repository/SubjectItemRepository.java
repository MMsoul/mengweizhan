/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.entity.SubjectItem
 *  com.mengweizhan.blog.repository.SubjectItemRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.Modifying
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 */
package com.mengweizhan.blog.repository;

import com.mengweizhan.blog.entity.SubjectItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubjectItemRepository
extends JpaRepository<SubjectItem, String> {
    @Query(value="SELECT i FROM SubjectItem i WHERE i.subject_uid = :subjectUid ORDER BY i.sort ASC")
    public List<SubjectItem> findBySubjectUidOrderBySortAsc(@Param(value="subjectUid") String var1);

    @Query(value="SELECT i FROM SubjectItem i WHERE i.blog_uid = :blogUid")
    public List<SubjectItem> findByBlogUid(@Param(value="blogUid") String var1);

    @Query(value="SELECT COUNT(i) > 0 FROM SubjectItem i WHERE i.subject_uid = :subjectUid AND i.blog_uid = :blogUid")
    public boolean existsItem(@Param(value="subjectUid") String var1, @Param(value="blogUid") String var2);

    @Modifying
    @Query(value="DELETE FROM SubjectItem i WHERE i.blog_uid = :blogUid")
    public void deleteByBlogUid(@Param(value="blogUid") String var1);

    @Query(value="SELECT si.subject_uid, COALESCE(SUM(b.click_count), 0) FROM subject_items si JOIN blogs b ON b.uid = si.blog_uid WHERE si.subject_uid IN (:subjectUids) AND b.status = 1 GROUP BY si.subject_uid", nativeQuery=true)
    public List<Object[]> sumClicksBySubjectUids(@Param(value="subjectUids") List<String> var1);

    @Query(value="SELECT si.subject_uid, COUNT(*) FROM subject_items si JOIN blogs b ON b.uid = si.blog_uid WHERE si.subject_uid IN (:subjectUids) AND b.status = 1 AND b.is_publish = 1 GROUP BY si.subject_uid", nativeQuery=true)
    public List<Object[]> countPublishedBlogsBySubjectUids(@Param(value="subjectUids") List<String> var1);

    @Modifying
    @Query(value="DELETE FROM SubjectItem i WHERE i.subject_uid = :subjectUid")
    public void deleteBySubjectUid(@Param(value="subjectUid") String var1);
}

