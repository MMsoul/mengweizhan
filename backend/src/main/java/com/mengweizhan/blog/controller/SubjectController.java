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

import com.fasterxml.jackson.core.type.TypeReference;
import com.mengweizhan.blog.dto.BlogMetaRow;
import com.mengweizhan.blog.entity.Picture;
import com.mengweizhan.blog.entity.Subject;
import com.mengweizhan.blog.entity.SubjectItem;
import com.mengweizhan.blog.repository.BlogRepository;
import com.mengweizhan.blog.repository.PictureRepository;
import com.mengweizhan.blog.repository.SubjectItemRepository;
import com.mengweizhan.blog.repository.SubjectRepository;
import com.mengweizhan.blog.service.CacheService;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    private static final Duration SUBJECT_CACHE_TTL = Duration.ofMinutes(2L);

    public record SubjectDetail(Subject subject, List<SubjectBlogItem> items) {
    }

    public record SubjectBlogItem(String item_uid, String blog_uid, Integer blog_oid, String title, Integer sort, String cover_url) {
    }

    private final SubjectRepository subjects;
    private final SubjectItemRepository items;
    private final BlogRepository blogs;
    private final PictureRepository pictures;
    private final CacheService cache;

    public SubjectController(SubjectRepository subjects, SubjectItemRepository items, BlogRepository blogs, PictureRepository pictures, CacheService cache) {
        this.subjects = subjects;
        this.items = items;
        this.blogs = blogs;
        this.pictures = pictures;
        this.cache = cache;
    }

    @GetMapping
    public List<Subject> list() {
        String key = "subject:list:v" + this.cache.version("subjects");
        return this.cache.getCached(key, new TypeReference<List<Subject>>() {}, SUBJECT_CACHE_TTL, () -> {
            List<Subject> list = this.subjects.findByStatusOrderBySortAsc(Integer.valueOf(1));
            this.fillComputedClickCounts(list);
            this.fillItemsCounts(list);
            return list;
        });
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
        String key = "subject:detail:v" + this.cache.version("subjects") + ":" + uid;
        return this.cache.getCached(key, SubjectDetail.class, SUBJECT_CACHE_TTL, () -> {
            Subject subject = (Subject)this.subjects.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "专题不存在"));
            this.fillComputedClickCounts(List.of(subject));
            this.fillItemsCounts(List.of(subject));
            List<SubjectItem> raw = this.items.findBySubjectUidOrderBySortAsc(uid);
            List<String> blogUids = raw.stream()
                    .map(it -> it.blog_uid)
                    .filter(u -> u != null && !u.isBlank())
                    .distinct()
                    .collect(Collectors.toList());
            Map<String, BlogMetaRow> byUid = new HashMap<>();
            if (!blogUids.isEmpty()) {
                for (BlogMetaRow row : this.blogs.findLightByUidIn(blogUids)) {
                    byUid.put(row.uid(), row);
                }
            }
            List<String> fileUids = byUid.values().stream()
                    .map(BlogMetaRow::file_uid)
                    .filter(u -> u != null && !u.isBlank())
                    .distinct()
                    .collect(Collectors.toList());
            HashMap<String, String> covers = new HashMap<String, String>();
            if (!fileUids.isEmpty()) {
                for (Picture p : this.pictures.findAllById(fileUids)) {
                    if (p.url == null || p.url.isBlank()) continue;
                    covers.put(p.uid, p.url);
                }
            }
            ArrayList<SubjectBlogItem> list = new ArrayList<SubjectBlogItem>();
            for (SubjectItem item : raw) {
                BlogMetaRow b2 = item.blog_uid == null ? null : byUid.get(item.blog_uid);
                if (b2 != null && !b2.isPublished()) continue;
                list.add(new SubjectBlogItem(
                        item.uid,
                        item.blog_uid,
                        b2 == null ? null : b2.oid(),
                        b2 == null ? null : b2.title(),
                        item.sort,
                        b2 == null ? null : covers.get(b2.file_uid())));
            }
            return new SubjectDetail(subject, list);
        });
    }
}


