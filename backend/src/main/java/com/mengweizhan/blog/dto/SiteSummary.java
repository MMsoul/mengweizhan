package com.mengweizhan.blog.dto;

import java.util.List;
import java.util.Map;

/**
 * 首页与关于页轻量统计汇总 DTO，替代原先拉取 size=200 全量列表的做法。
 */
public record SiteSummary(
        long total,
        long total_reads,
        Map<String, Long> sort_counts,
        List<TopBlogItem> top_clicked,
        List<AuthorRankItem> author_rank,
        List<Integer> oids
) {
    public record TopBlogItem(Integer oid, String title, Long click_count) {}

    public record AuthorRankItem(String name, long count) {}
}
