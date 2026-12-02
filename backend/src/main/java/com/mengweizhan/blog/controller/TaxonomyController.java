/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.core.type.TypeReference
 *  com.mengweizhan.blog.controller.TaxonomyController
 *  com.mengweizhan.blog.entity.BlogSort
 *  com.mengweizhan.blog.entity.Tag
 *  com.mengweizhan.blog.repository.BlogSortRepository
 *  com.mengweizhan.blog.repository.TagRepository
 *  com.mengweizhan.blog.service.CacheService
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mengweizhan.blog.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.mengweizhan.blog.entity.BlogSort;
import com.mengweizhan.blog.entity.Tag;
import com.mengweizhan.blog.repository.BlogSortRepository;
import com.mengweizhan.blog.repository.TagRepository;
import com.mengweizhan.blog.service.CacheService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api"})
public class TaxonomyController {
    private final BlogSortRepository sorts;
    private final TagRepository tags;
    private final CacheService cache;

    public TaxonomyController(BlogSortRepository sorts, TagRepository tags, CacheService cache) {
        this.sorts = sorts;
        this.tags = tags;
        this.cache = cache;
    }

    @GetMapping(value={"/sorts"})
    public List<BlogSort> sorts() {
        return this.cache.getCachedList("sorts", new TypeReference<List<BlogSort>>() {}, () -> this.sorts.findByStatusOrderBySortAsc(Integer.valueOf(1)));
    }

    @GetMapping(value={"/tags"})
    public List<Tag> tags() {
        return this.cache.getCachedList("tags", new TypeReference<List<Tag>>() {}, () -> this.tags.findByStatusOrderBySortAsc(Integer.valueOf(1)));
    }
}

