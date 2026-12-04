/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.AdminBlogItem
 *  com.mengweizhan.blog.dto.BlogDetail
 *  com.mengweizhan.blog.dto.BlogListItem
 *  com.mengweizhan.blog.dto.BlogRequest
 *  com.mengweizhan.blog.dto.PageResponse
 *  com.mengweizhan.blog.entity.Blog
 *  com.mengweizhan.blog.entity.BlogSort
 *  com.mengweizhan.blog.entity.Picture
 *  com.mengweizhan.blog.entity.Tag
 *  com.mengweizhan.blog.repository.BlogRepository
 *  com.mengweizhan.blog.repository.BlogSortRepository
 *  com.mengweizhan.blog.repository.CommentRepository
 *  com.mengweizhan.blog.repository.PictureRepository
 *  com.mengweizhan.blog.repository.SubjectItemRepository
 *  com.mengweizhan.blog.repository.TagRepository
 *  com.mengweizhan.blog.service.BlogService
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.PageRequest
 *  org.springframework.data.domain.Pageable
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 *  org.springframework.web.server.ResponseStatusException
 */
package com.mengweizhan.blog.service;

import com.mengweizhan.blog.dto.AdminBlogItem;
import com.mengweizhan.blog.dto.BlogDetail;
import com.mengweizhan.blog.dto.BlogListItem;
import com.mengweizhan.blog.dto.BlogRequest;
import com.mengweizhan.blog.dto.PageResponse;
import com.mengweizhan.blog.entity.Blog;
import com.mengweizhan.blog.entity.BlogSort;
import com.mengweizhan.blog.entity.Picture;
import com.mengweizhan.blog.entity.Tag;
import com.mengweizhan.blog.repository.BlogRepository;
import com.mengweizhan.blog.repository.BlogSortRepository;
import com.mengweizhan.blog.repository.CommentRepository;
import com.mengweizhan.blog.repository.PictureRepository;
import com.mengweizhan.blog.repository.SubjectItemRepository;
import com.mengweizhan.blog.repository.TagRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/*
 * Exception performing whole class analysis ignored.
 */
@Service
public class BlogService {
    private static final Logger log = LoggerFactory.getLogger(BlogService.class);
    private final BlogRepository blogs;
    private final PictureRepository pictures;
    private final BlogSortRepository sortRepo;
    private final TagRepository tagRepo;
    private final CommentRepository comments;
    private final SubjectItemRepository subjectItems;

    public BlogService(BlogRepository blogs, PictureRepository pictures, BlogSortRepository sortRepo, TagRepository tagRepo, CommentRepository comments, SubjectItemRepository subjectItems) {
        this.blogs = blogs;
        this.pictures = pictures;
        this.sortRepo = sortRepo;
        this.tagRepo = tagRepo;
        this.comments = comments;
        this.subjectItems = subjectItems;
    }

    private Map<String, String> coverUrls(List<Blog> list) {
        List<String> uids = list.stream().map(b -> b.file_uid).filter(u -> u != null && !u.isBlank()).distinct().collect(Collectors.toList());
        HashMap<String, String> map = new HashMap<String, String>();
        if (uids.isEmpty()) {
            return map;
        }
        for (Picture p : this.pictures.findAllById(uids)) {
            if (p.url == null || p.url.isBlank()) continue;
            map.put(p.uid, p.url);
        }
        return map;
    }

    private String coverUrl(Blog b) {
        if (b.file_uid == null || b.file_uid.isBlank()) {
            return null;
        }
        return this.pictures.findById(b.file_uid).map(p -> p.url).orElse(null);
    }

    public PageResponse<BlogListItem> listBlogs(String sortUid, String tagUid, String keyword, int page, int size, int status) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        PageRequest pr = PageRequest.of((int)(safePage - 1), (int)safeSize);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        Page<Blog> result;
        if (kw != null) {
            result = sortUid != null && !sortUid.isBlank() ? this.blogs.findByStatusAndBlogSortUidAndKeyword(Integer.valueOf(status), sortUid.trim(), kw, (Pageable)pr) : (tagUid != null && !tagUid.isBlank() ? this.blogs.findByStatusAndTagUidAndKeyword(Integer.valueOf(status), tagUid.trim(), kw, (Pageable)pr) : this.blogs.findByStatusAndKeyword(Integer.valueOf(status), kw, (Pageable)pr));
        } else {
            result = sortUid != null && !sortUid.isBlank() ? this.blogs.findByStatusAndBlogSortUid(Integer.valueOf(status), sortUid.trim(), (Pageable)pr) : (tagUid != null && !tagUid.isBlank() ? this.blogs.findByStatusAndTagUid(Integer.valueOf(status), tagUid.trim(), (Pageable)pr) : this.blogs.findByStatus(Integer.valueOf(status), (Pageable)pr));
        }
        Map covers = this.coverUrls(result.getContent());
        return new PageResponse(result.getContent().stream().map(b -> BlogListItem.from((Blog)b, (String)((String)covers.get(b.file_uid)))).collect(Collectors.toList()), result.getTotalElements(), safePage, safeSize);
    }

    public static boolean isPublished(Blog blog) {
        return blog != null && Integer.valueOf(1).equals(blog.status) && Integer.valueOf(1).equals(blog.is_publish);
    }

    @Transactional
    public BlogDetail getBlog(int oid) {
        Blog blog = (Blog)this.blogs.findById(oid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728"));
        if (!BlogService.isPublished((Blog)blog)) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728");
        }
        try {
            blog.click_count = (blog.click_count == null ? 0L : blog.click_count) + 1L;
            this.blogs.save(blog);
        }
        catch (Exception e) {
            log.warn("\u70b9\u51fb\u6570+1 \u5931\u8d25 oid={}\uff1a{}", oid, e.getMessage());
        }
        return BlogDetail.from((Blog)blog, (String)this.coverUrl(blog));
    }

    public BlogDetail getBlogForAdmin(int oid) {
        Blog blog = (Blog)this.blogs.findById(oid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728"));
        return BlogDetail.from((Blog)blog, (String)this.coverUrl(blog));
    }

    public PageResponse<AdminBlogItem> listAdminBlogs(Integer status, String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        PageRequest pr = PageRequest.of((int)(safePage - 1), (int)safeSize);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        Page<Blog> result = this.blogs.findAdmin(status, kw, (Pageable)pr);
        Map covers = this.coverUrls(result.getContent());
        HashMap<String, String> sortNames = new HashMap<String, String>();
        for (BlogSort s : this.sortRepo.findAll()) {
            sortNames.put(s.uid, s.sort_name);
        }
        HashMap<String, String> tagNames = new HashMap<String, String>();
        for (Tag t : this.tagRepo.findAll()) {
            tagNames.put(t.uid, t.content);
        }
        return new PageResponse(result.getContent().stream().map(b -> AdminBlogItem.from((Blog)b, (String)(b.blog_sort_uid == null ? null : (String)sortNames.get(b.blog_sort_uid)), (List)this.tagNamesOf(b, tagNames), (String)((String)covers.get(b.file_uid)))).collect(Collectors.toList()), result.getTotalElements(), safePage, safeSize);
    }

    private List<String> tagNamesOf(Blog b, Map<String, String> tagNames) {
        if (b.tag_uids == null || b.tag_uids.isBlank()) {
            return List.of();
        }
        ArrayList<String> names = new ArrayList<String>();
        for (String uid : b.tag_uids.split(",")) {
            String name = tagNames.get(uid.trim());
            if (name == null || name.isBlank()) continue;
            names.add(name);
        }
        return names;
    }

    @Transactional
    public BlogDetail setBlogStatus(int oid, Integer status) {
        if (status == null || status != 0 && status != 1) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "status \u53ea\u80fd\u662f 0\uff08\u8349\u7a3f\uff09\u6216 1\uff08\u53d1\u5e03\uff09");
        }
        Blog blog = (Blog)this.blogs.findById(oid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728"));
        blog.status = status;
        blog.is_publish = status;
        blog.update_time = LocalDateTime.now();
        return BlogDetail.from((Blog)((Blog)this.blogs.save(blog)), (String)this.coverUrl(blog));
    }

    @Transactional
    public void deleteBlog(int oid) {
        Blog blog = (Blog)this.blogs.findById(oid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728"));
        this.comments.deleteByBlogOid(Integer.valueOf(oid));
        if (blog.uid != null) {
            this.subjectItems.deleteByBlogUid(blog.uid);
        }
        this.blogs.delete(blog);
    }

    @Transactional
    public BlogDetail saveBlog(BlogRequest req, String adminUid) {
        Blog blog;
        if (req == null) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u6807\u9898\u4e0d\u80fd\u4e3a\u7a7a");
        }
        if (req.oid() == null && (req.title() == null || req.title().isBlank())) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u6807\u9898\u4e0d\u80fd\u4e3a\u7a7a");
        }
        if (req.title() != null && req.title().isBlank()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u6807\u9898\u4e0d\u80fd\u4e3a\u7a7a");
        }
        if (req.status() != null && req.status() != 0 && req.status() != 1) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "status \u53ea\u80fd\u662f 0\uff08\u8349\u7a3f\uff09\u6216 1\uff08\u53d1\u5e03\uff09");
        }
        if (req.oid() != null) {
            blog = (Blog)this.blogs.findById(req.oid()).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728"));
            if (req.title() != null) {
                blog.title = req.title().trim();
            }
            if (req.summary() != null) {
                blog.summary = req.summary();
            }
            if (req.content() != null) {
                blog.content = req.content();
                blog.char_count = (long) req.content().replaceAll("<[^>]*>", "").length();
            }
            if (req.tag_uids() != null) {
                blog.tag_uids = req.tag_uids();
            }
            if (req.file_uid() != null) {
                blog.file_uid = req.file_uid();
            }
            if (req.status() != null) {
                blog.status = req.status();
                blog.is_publish = req.status();
            }
            if (req.blog_sort_uid() != null) {
                blog.blog_sort_uid = req.blog_sort_uid();
            }
            if (req.author() != null) {
                blog.author = req.author();
            }
            if (req.is_original() != null) {
                blog.is_original = req.is_original();
            }
            if (req.level() != null) {
                blog.level = req.level();
            }
            if (req.open_comment() != null) {
                blog.open_comment = req.open_comment();
            }
            if (req.type() != null) {
                blog.type = req.type();
            }
            if (req.outside_link() != null) {
                blog.outside_link = req.outside_link();
            }
        } else {
            blog = new Blog();
            blog.uid = UUID.randomUUID().toString().replace("-", "");
            blog.create_time = LocalDateTime.now();
            blog.click_count = 0L;
            blog.collect_count = 0L;
            blog.praise_count = 0L;
            blog.comment_count = 0L;
            blog.title = req.title().trim();
            blog.summary = req.summary();
            blog.content = req.content();
            blog.tag_uids = req.tag_uids();
            blog.file_uid = req.file_uid();
            int status = req.status() == null ? 0 : req.status();
            blog.status = status;
            blog.blog_sort_uid = req.blog_sort_uid();
            blog.author = req.author();
            blog.is_original = req.is_original() == null ? 1 : req.is_original();
            blog.level = req.level() == null ? 0 : req.level();
            blog.open_comment = req.open_comment() == null ? 1 : req.open_comment();
            blog.type = req.type() == null ? 0 : req.type();
            blog.outside_link = req.outside_link();
            blog.is_publish = status;
            if (req.content() != null) {
                blog.char_count = (long) req.content().replaceAll("<[^>]*>", "").length();
            }
        }
        blog.admin_uid = adminUid;
        blog.update_time = LocalDateTime.now();
        Blog saved = (Blog)this.blogs.save(blog);
        return BlogDetail.from((Blog)saved, (String)this.coverUrl(saved));
    }
}

