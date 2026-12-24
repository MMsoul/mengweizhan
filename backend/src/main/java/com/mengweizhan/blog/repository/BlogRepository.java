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

import com.mengweizhan.blog.dto.BlogListItem;
import com.mengweizhan.blog.dto.BlogMetaRow;
import com.mengweizhan.blog.entity.Blog;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BlogRepository
extends JpaRepository<Blog, Integer> {
    String LIST_SELECT = "SELECT new com.mengweizhan.blog.dto.BlogListItem(b.oid, b.uid, b.title, b.summary, b.tag_uids, b.click_count, b.collect_count, b.file_uid, b.status, b.create_time, b.update_time, b.author, b.blog_sort_uid, b.is_original, b.praise_count, b.comment_count) FROM Blog b ";
    String META_SELECT = "SELECT new com.mengweizhan.blog.dto.BlogMetaRow(b.oid, b.uid, b.title, b.blog_sort_uid, b.file_uid, b.click_count, b.author, b.status, b.is_publish, b.create_time) FROM Blog b ";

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

    @Query(value=LIST_SELECT + "WHERE b.status = :status ORDER BY b.sort ASC, b.create_time DESC",
           countQuery="SELECT COUNT(b) FROM Blog b WHERE b.status = :status")
    public Page<BlogListItem> findListByStatus(@Param(value="status") Integer status, Pageable pageable);

    @Query(value=LIST_SELECT + "WHERE b.status = :status AND b.blog_sort_uid = :sortUid ORDER BY b.sort ASC, b.create_time DESC",
           countQuery="SELECT COUNT(b) FROM Blog b WHERE b.status = :status AND b.blog_sort_uid = :sortUid")
    public Page<BlogListItem> findListByStatusAndBlogSortUid(@Param(value="status") Integer status, @Param(value="sortUid") String sortUid, Pageable pageable);

    @Query(value=LIST_SELECT + "WHERE b.status = :status AND b.tag_uids LIKE CONCAT('%', :tagUid, '%') ORDER BY b.sort ASC, b.create_time DESC",
           countQuery="SELECT COUNT(b) FROM Blog b WHERE b.status = :status AND b.tag_uids LIKE CONCAT('%', :tagUid, '%')")
    public Page<BlogListItem> findListByStatusAndTagUid(@Param(value="status") Integer status, @Param(value="tagUid") String tagUid, Pageable pageable);

    @Query(value=LIST_SELECT + "WHERE b.status = :status AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%')) ORDER BY b.sort ASC, b.create_time DESC",
           countQuery="SELECT COUNT(b) FROM Blog b WHERE b.status = :status AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%'))")
    public Page<BlogListItem> findListByStatusAndKeyword(@Param(value="status") Integer status, @Param(value="keyword") String keyword, Pageable pageable);

    @Query(value=LIST_SELECT + "WHERE b.status = :status AND b.blog_sort_uid = :sortUid AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%')) ORDER BY b.sort ASC, b.create_time DESC",
           countQuery="SELECT COUNT(b) FROM Blog b WHERE b.status = :status AND b.blog_sort_uid = :sortUid AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%'))")
    public Page<BlogListItem> findListByStatusAndBlogSortUidAndKeyword(@Param(value="status") Integer status, @Param(value="sortUid") String sortUid, @Param(value="keyword") String keyword, Pageable pageable);

    @Query(value=LIST_SELECT + "WHERE b.status = :status AND b.tag_uids LIKE CONCAT('%', :tagUid, '%') AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%')) ORDER BY b.sort ASC, b.create_time DESC",
           countQuery="SELECT COUNT(b) FROM Blog b WHERE b.status = :status AND b.tag_uids LIKE CONCAT('%', :tagUid, '%') AND (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%'))")
    public Page<BlogListItem> findListByStatusAndTagUidAndKeyword(@Param(value="status") Integer status, @Param(value="tagUid") String tagUid, @Param(value="keyword") String keyword, Pageable pageable);

    // 统一列表查询：分类/标签/关键词均可空；excludeDaily 时按日报标题格式
    // 「AI 日报 YYYY-MM-DD｜...」在库里排除（与前端 isAiDailyTitle 同口径），
    // 首页不再需要全量拉取后本地过滤分页。LIKE 中 _ 匹配单个字符（日期位）。
    String LIST_WHERE = "WHERE b.status = :status "
            + "AND (:sortUid IS NULL OR b.blog_sort_uid = :sortUid) "
            + "AND (:tagUid IS NULL OR b.tag_uids LIKE CONCAT('%', :tagUid, '%')) "
            + "AND (:keyword IS NULL OR (b.title LIKE CONCAT('%', :keyword, '%') OR b.summary LIKE CONCAT('%', :keyword, '%') OR b.content LIKE CONCAT('%', :keyword, '%'))) "
            + "AND (:excludeDaily = false OR (b.title NOT LIKE 'AI 日报 ____-__-__%' AND b.title NOT LIKE 'AI日报____-__-__%'))";

    @Query(value=LIST_SELECT + LIST_WHERE + " ORDER BY b.sort ASC, b.create_time DESC",
           countQuery="SELECT COUNT(b) FROM Blog b " + LIST_WHERE)
    public Page<BlogListItem> findList(@Param(value="status") Integer status,
                                       @Param(value="sortUid") String sortUid,
                                       @Param(value="tagUid") String tagUid,
                                       @Param(value="keyword") String keyword,
                                       @Param(value="excludeDaily") boolean excludeDaily,
                                       Pageable pageable);

    @Query(value=META_SELECT + "WHERE b.status = 1 AND b.is_publish = 1 ORDER BY b.create_time DESC, b.oid DESC")
    public List<BlogMetaRow> findLightPublishedMeta();

    @Query(value=META_SELECT + "WHERE b.uid IN :uids")
    public List<BlogMetaRow> findLightByUidIn(@Param(value="uids") Collection<String> uids);

    @Modifying
    @Query(value="UPDATE Blog b SET b.click_count = COALESCE(b.click_count, 0) + 1 WHERE b.oid = :oid")
    public int incrementClickCount(@Param(value="oid") Integer oid);

    @Query(value="SELECT COUNT(b) > 0 FROM Blog b WHERE b.oid = :oid AND b.status = 1 AND b.is_publish = 1")
    public boolean isPublishedByOid(@Param(value="oid") Integer oid);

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


