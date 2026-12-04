/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.controller.SubjectController
 *  com.mengweizhan.blog.controller.SubjectController$SubjectBlogItem
 *  com.mengweizhan.blog.controller.SubjectController$SubjectDetail
 *  com.mengweizhan.blog.entity.Blog
 *  com.mengweizhan.blog.entity.Picture
 *  com.mengweizhan.blog.entity.Subject
 *  com.mengweizhan.blog.entity.SubjectItem
 *  com.mengweizhan.blog.repository.BlogRepository
 *  com.mengweizhan.blog.repository.PictureRepository
 *  com.mengweizhan.blog.repository.SubjectItemRepository
 *  com.mengweizhan.blog.repository.SubjectRepository
 *  com.mengweizhan.blog.service.BlogService
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 *  org.springframework.web.server.ResponseStatusException
 */
package com.mengweizhan.blog.controller;

import com.mengweizhan.blog.controller.SubjectController;
import com.mengweizhan.blog.entity.Blog;
import com.mengweizhan.blog.entity.Picture;
import com.mengweizhan.blog.entity.Subject;
import com.mengweizhan.blog.entity.SubjectItem;
import com.mengweizhan.blog.repository.BlogRepository;
import com.mengweizhan.blog.repository.PictureRepository;
import com.mengweizhan.blog.repository.SubjectItemRepository;
import com.mengweizhan.blog.repository.SubjectRepository;
import com.mengweizhan.blog.service.BlogService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value={"/api/subjects"})
public class SubjectController {
    public record SubjectDetail(Subject subject, List<SubjectBlogItem> items) {
    }

    public record SubjectBlogItem(String item_uid, String blog_uid, Integer blog_oid, String title, Integer sort, String cover_url) {
    }

    private final SubjectRepository subjects;
    private final SubjectItemRepository items;
    private final BlogRepository blogs;
    private final PictureRepository pictures;

    public SubjectController(SubjectRepository subjects, SubjectItemRepository items, BlogRepository blogs, PictureRepository pictures) {
        this.subjects = subjects;
        this.items = items;
        this.blogs = blogs;
        this.pictures = pictures;
    }

    @GetMapping
    public List<Subject> list() {
        List<Subject> list = this.subjects.findByStatusOrderBySortAsc(Integer.valueOf(1));
        this.fillComputedClickCounts(list);
        this.fillItemsCounts(list);
        return list;
    }

    private void fillComputedClickCounts(List<Subject> list) {
        if (list.isEmpty()) {
            return;
        }
        List<String> uids = list.stream().map(s -> s.uid).collect(Collectors.toList());
        HashMap<String, Long> sums = new HashMap<String, Long>();
        for (Object[] row : this.items.sumClicksBySubjectUids(uids)) {
            sums.put((String)row[0], ((Number)row[1]).longValue());
        }
        for (Subject s2 : list) {
            s2.click_count = sums.getOrDefault(s2.uid, 0L);
        }
    }

    private void fillItemsCounts(List<Subject> list) {
        if (list.isEmpty()) {
            return;
        }
        List<String> uids = list.stream().map(s -> s.uid).collect(Collectors.toList());
        HashMap<String, Long> counts = new HashMap<String, Long>();
        for (Object[] row : this.items.countPublishedBlogsBySubjectUids(uids)) {
            counts.put((String)row[0], ((Number)row[1]).longValue());
        }
        for (Subject s2 : list) {
            s2.itemsCount = counts.getOrDefault(s2.uid, 0L);
        }
    }

    @GetMapping(value={"/{uid}"})
    public SubjectDetail detail(@PathVariable String uid) {
        Subject subject = (Subject)this.subjects.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u4e13\u9898\u4e0d\u5b58\u5728"));
        this.fillComputedClickCounts(List.of(subject));
        this.fillItemsCounts(List.of(subject));
        List<SubjectItem> raw = this.items.findBySubjectUidOrderBySortAsc(uid);
        List<Blog> found = raw.stream().map(it -> it.blog_uid == null ? null : (Blog)this.blogs.findByUid(it.blog_uid).orElse(null)).collect(Collectors.toList());
        List<String> uids = found.stream().map(b -> b == null ? null : b.file_uid).filter(u -> u != null && !u.isBlank()).distinct().collect(Collectors.toList());
        HashMap<String, String> covers = new HashMap<String, String>();
        if (!uids.isEmpty()) {
            for (Picture p : this.pictures.findAllById(uids)) {
                if (p.url == null || p.url.isBlank()) continue;
                covers.put(p.uid, p.url);
            }
        }
        ArrayList<SubjectBlogItem> list = new ArrayList<SubjectBlogItem>();
        for (int i = 0; i < raw.size(); ++i) {
            Blog b2 = (Blog)found.get(i);
            if (b2 != null && !BlogService.isPublished((Blog)b2)) continue;
            list.add(new SubjectBlogItem(((SubjectItem)raw.get((int)i)).uid, ((SubjectItem)raw.get((int)i)).blog_uid, b2 == null ? null : b2.oid, b2 == null ? null : b2.title, ((SubjectItem)raw.get((int)i)).sort, b2 == null ? null : (String)covers.get(b2.file_uid)));
        }
        return new SubjectDetail(subject, list);
    }
}

