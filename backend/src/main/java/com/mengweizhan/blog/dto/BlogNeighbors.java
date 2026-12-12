package com.mengweizhan.blog.dto;

/**
 * 文章详情页上一篇 / 下一篇轻量导航 DTO。
 */
public record BlogNeighbors(
        NavItem prev,
        NavItem next
) {
    public record NavItem(Integer oid, String title) {}
}
