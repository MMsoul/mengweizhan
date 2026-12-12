package com.mengweizhan.blog.dto;

import java.time.LocalDateTime;

/**
 * 轻量化文章元数据投影：用于统计汇总、上下篇导航、专栏章节等场景，
 * 绝不从数据库读取 @Lob content 正文大字段。
 */
public record BlogMetaRow(
        Integer oid,
        String uid,
        String title,
        String blog_sort_uid,
        String file_uid,
        Long click_count,
        String author,
        Integer status,
        Integer is_publish,
        LocalDateTime create_time
) {
    public boolean isPublished() {
        return Integer.valueOf(1).equals(status) && Integer.valueOf(1).equals(is_publish);
    }
}
