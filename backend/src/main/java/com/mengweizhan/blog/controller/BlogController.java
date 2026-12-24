/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.controller.BlogController
 *  com.mengweizhan.blog.dto.BlogDetail
 *  com.mengweizhan.blog.dto.BlogListItem
 *  com.mengweizhan.blog.dto.PageResponse
 *  com.mengweizhan.blog.service.BlogService
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mengweizhan.blog.controller;

import com.mengweizhan.blog.dto.BlogDetail;
import com.mengweizhan.blog.dto.BlogListItem;
import com.mengweizhan.blog.dto.BlogNeighbors;
import com.mengweizhan.blog.dto.PageResponse;
import com.mengweizhan.blog.dto.SiteSummary;
import com.mengweizhan.blog.service.BlogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/blogs"})
public class BlogController {
    private final BlogService blogs;

    public BlogController(BlogService blogs) {
        this.blogs = blogs;
    }

    @GetMapping
    public PageResponse<BlogListItem> list(@RequestParam(required=false) String sortUid, @RequestParam(required=false) String tagUid, @RequestParam(required=false) String keyword, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size, @RequestParam(defaultValue="1") int status, @RequestParam(defaultValue="false") boolean excludeDaily) {
        return this.blogs.listBlogs(sortUid, tagUid, keyword, page, size, status, excludeDaily);
    }

    @GetMapping(value={"/summary"})
    public SiteSummary summary() {
        return this.blogs.getSiteSummary();
    }

    @GetMapping(value={"/{oid:\\d+}"})
    public BlogDetail detail(@PathVariable int oid) {
        return this.blogs.getBlog(oid);
    }

    @GetMapping(value={"/{oid:\\d+}/neighbors"})
    public BlogNeighbors neighbors(@PathVariable int oid) {
        return this.blogs.getNeighbors(oid);
    }
}


