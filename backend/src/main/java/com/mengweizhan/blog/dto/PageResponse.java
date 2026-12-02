package com.mengweizhan.blog.dto;

import java.util.List;

// 反编译整理：原始为 Java record，CFR 展开的冗余字段/构造器/访问器已去除。
public record PageResponse<T>(List<T> items, long total, int page, int size) {
}
