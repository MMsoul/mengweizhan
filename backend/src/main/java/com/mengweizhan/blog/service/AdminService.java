/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.AdminPictureItem
 *  com.mengweizhan.blog.dto.AdminQuestionItem
 *  com.mengweizhan.blog.dto.AdminUserItem
 *  com.mengweizhan.blog.dto.PageResponse
 *  com.mengweizhan.blog.dto.PictureSortRequest
 *  com.mengweizhan.blog.dto.QuestionRequest
 *  com.mengweizhan.blog.dto.SortRequest
 *  com.mengweizhan.blog.dto.SubjectRequest
 *  com.mengweizhan.blog.dto.TagRequest
 *  com.mengweizhan.blog.entity.Blog
 *  com.mengweizhan.blog.entity.BlogSort
 *  com.mengweizhan.blog.entity.Picture
 *  com.mengweizhan.blog.entity.PictureSort
 *  com.mengweizhan.blog.entity.Question
 *  com.mengweizhan.blog.entity.Subject
 *  com.mengweizhan.blog.entity.SubjectItem
 *  com.mengweizhan.blog.entity.Tag
 *  com.mengweizhan.blog.entity.User
 *  com.mengweizhan.blog.repository.BlogRepository
 *  com.mengweizhan.blog.repository.BlogSortRepository
 *  com.mengweizhan.blog.repository.CommentRepository
 *  com.mengweizhan.blog.repository.PictureRepository
 *  com.mengweizhan.blog.repository.PictureSortRepository
 *  com.mengweizhan.blog.repository.QuestionRepository
 *  com.mengweizhan.blog.repository.SubjectItemRepository
 *  com.mengweizhan.blog.repository.SubjectRepository
 *  com.mengweizhan.blog.repository.TagRepository
 *  com.mengweizhan.blog.repository.UserRepository
 *  com.mengweizhan.blog.service.AdminService
 *  com.mengweizhan.blog.service.AuthService
 *  com.mengweizhan.blog.service.CacheService
 *  com.mengweizhan.blog.service.TokenService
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

import com.mengweizhan.blog.dto.AdminPictureItem;
import com.mengweizhan.blog.dto.AdminQuestionItem;
import com.mengweizhan.blog.dto.AdminUserItem;
import com.mengweizhan.blog.dto.PageResponse;
import com.mengweizhan.blog.dto.PictureSortRequest;
import com.mengweizhan.blog.dto.QuestionRequest;
import com.mengweizhan.blog.dto.SortRequest;
import com.mengweizhan.blog.dto.SubjectRequest;
import com.mengweizhan.blog.dto.TagRequest;
import com.mengweizhan.blog.entity.Blog;
import com.mengweizhan.blog.entity.BlogSort;
import com.mengweizhan.blog.entity.Picture;
import com.mengweizhan.blog.entity.PictureSort;
import com.mengweizhan.blog.entity.Question;
import com.mengweizhan.blog.entity.Subject;
import com.mengweizhan.blog.entity.SubjectItem;
import com.mengweizhan.blog.entity.Tag;
import com.mengweizhan.blog.entity.User;
import com.mengweizhan.blog.repository.BlogRepository;
import com.mengweizhan.blog.repository.BlogSortRepository;
import com.mengweizhan.blog.repository.CommentRepository;
import com.mengweizhan.blog.repository.PictureRepository;
import com.mengweizhan.blog.repository.PictureSortRepository;
import com.mengweizhan.blog.repository.QuestionRepository;
import com.mengweizhan.blog.repository.SubjectItemRepository;
import com.mengweizhan.blog.repository.SubjectRepository;
import com.mengweizhan.blog.repository.TagRepository;
import com.mengweizhan.blog.repository.UserRepository;
import com.mengweizhan.blog.service.AuthService;
import com.mengweizhan.blog.service.CacheService;
import com.mengweizhan.blog.service.TokenService;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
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
public class AdminService {
    private final BlogRepository blogs;
    private final BlogSortRepository sorts;
    private final TagRepository tags;
    private final SubjectRepository subjects;
    private final SubjectItemRepository subjectItems;
    private final QuestionRepository questions;
    private final CommentRepository comments;
    private final PictureRepository pictures;
    private final PictureSortRepository pictureSorts;
    private final UserRepository users;
    private final TokenService tokens;
    private final CacheService cache;

    public AdminService(BlogRepository blogs, BlogSortRepository sorts, TagRepository tags, SubjectRepository subjects, SubjectItemRepository subjectItems, QuestionRepository questions, CommentRepository comments, PictureRepository pictures, PictureSortRepository pictureSorts, UserRepository users, TokenService tokens, CacheService cache) {
        this.blogs = blogs;
        this.sorts = sorts;
        this.tags = tags;
        this.subjects = subjects;
        this.subjectItems = subjectItems;
        this.questions = questions;
        this.comments = comments;
        this.pictures = pictures;
        this.pictureSorts = pictureSorts;
        this.users = users;
        this.tokens = tokens;
        this.cache = cache;
    }

    private static String newUid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static void requireName(String name, String what) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, what + "\u4e0d\u80fd\u4e3a\u7a7a");
        }
    }

    @Transactional
    public BlogSort createSort(SortRequest req) {
        AdminService.requireName((String)req.sort_name(), (String)"\u5206\u7c7b\u540d");
        BlogSort s = new BlogSort();
        s.uid = AdminService.newUid();
        s.sort_name = req.sort_name().trim();
        s.content = req.content();
        s.status = req.status() == null ? 1 : req.status();
        s.sort = req.sort() == null ? 0 : req.sort();
        s.click_count = 0L;
        BlogSort saved = (BlogSort)this.sorts.save(s);
        this.cache.evict(new String[]{"sorts"});
        return saved;
    }

    @Transactional
    public BlogSort updateSort(String uid, SortRequest req) {
        AdminService.requireName((String)req.sort_name(), (String)"\u5206\u7c7b\u540d");
        BlogSort s = (BlogSort)this.sorts.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u5206\u7c7b\u4e0d\u5b58\u5728"));
        s.sort_name = req.sort_name().trim();
        s.content = req.content();
        if (req.status() != null) {
            s.status = req.status();
        }
        if (req.sort() != null) {
            s.sort = req.sort();
        }
        BlogSort saved = (BlogSort)this.sorts.save(s);
        this.cache.evict(new String[]{"sorts"});
        return saved;
    }

    @Transactional
    public void deleteSort(String uid) {
        BlogSort s = (BlogSort)this.sorts.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u5206\u7c7b\u4e0d\u5b58\u5728"));
        long used = this.blogs.countBySortUid(uid);
        if (used > 0L) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8be5\u5206\u7c7b\u4e0b\u8fd8\u6709 " + used + " \u7bc7\u6587\u7ae0\uff0c\u8bf7\u5148\u628a\u8fd9\u4e9b\u6587\u7ae0\u79fb\u5230\u522b\u7684\u5206\u7c7b\u6216\u5220\u9664");
        }
        this.sorts.delete(s);
        this.cache.evict(new String[]{"sorts"});
    }

    @Transactional
    public Tag createTag(TagRequest req) {
        AdminService.requireName((String)req.content(), (String)"\u6807\u7b7e\u540d");
        Tag t = new Tag();
        t.uid = AdminService.newUid();
        t.content = req.content().trim();
        t.status = req.status() == null ? 1 : req.status();
        t.sort = req.sort() == null ? 0 : req.sort();
        t.click_count = 0L;
        Tag saved = (Tag)this.tags.save(t);
        this.cache.evict(new String[]{"tags"});
        return saved;
    }

    @Transactional
    public Tag updateTag(String uid, TagRequest req) {
        AdminService.requireName((String)req.content(), (String)"\u6807\u7b7e\u540d");
        Tag t = (Tag)this.tags.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6807\u7b7e\u4e0d\u5b58\u5728"));
        t.content = req.content().trim();
        if (req.status() != null) {
            t.status = req.status();
        }
        if (req.sort() != null) {
            t.sort = req.sort();
        }
        Tag saved = (Tag)this.tags.save(t);
        this.cache.evict(new String[]{"tags"});
        return saved;
    }

    public long countTagUsage(String uid) {
        return this.blogs.findAllTagUids().stream().filter(s -> Arrays.asList(s.split(",")).contains(uid)).count();
    }

    @Transactional
    public void deleteTag(String uid) {
        Tag t = (Tag)this.tags.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6807\u7b7e\u4e0d\u5b58\u5728"));
        long used = this.countTagUsage(uid);
        if (used > 0L) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8be5\u6807\u7b7e\u6b63\u88ab " + used + " \u7bc7\u6587\u7ae0\u4f7f\u7528\uff0c\u8bf7\u5148\u53d6\u6d88\u8fd9\u4e9b\u6587\u7ae0\u7684\u6807\u7b7e");
        }
        this.tags.delete(t);
        this.cache.evict(new String[]{"tags"});
    }

    @Transactional
    public Subject createSubject(SubjectRequest req) {
        AdminService.requireName((String)req.subject_name(), (String)"\u4e13\u680f\u540d");
        Subject s = new Subject();
        s.uid = AdminService.newUid();
        s.subject_name = req.subject_name().trim();
        s.summary = req.summary();
        s.file_uid = req.file_uid();
        s.status = req.status() == null ? 1 : req.status();
        s.sort = req.sort() == null ? 0 : req.sort();
        s.author = req.author();
        s.content = req.content();
        s.click_count = 0L;
        s.collect_count = 0L;
        Subject saved = (Subject)this.subjects.save(s);
        this.cache.bumpVersion("subjects");
        return saved;
    }

    @Transactional
    public Subject updateSubject(String uid, SubjectRequest req) {
        AdminService.requireName((String)req.subject_name(), (String)"\u4e13\u680f\u540d");
        Subject s = (Subject)this.subjects.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u4e13\u680f\u4e0d\u5b58\u5728"));
        s.subject_name = req.subject_name().trim();
        s.summary = req.summary();
        s.file_uid = req.file_uid();
        if (req.status() != null) {
            s.status = req.status();
        }
        if (req.sort() != null) {
            s.sort = req.sort();
        }
        s.author = req.author();
        s.content = req.content();
        Subject saved = (Subject)this.subjects.save(s);
        this.cache.bumpVersion("subjects");
        return saved;
    }

    @Transactional
    public void deleteSubject(String uid) {
        Subject s = (Subject)this.subjects.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u4e13\u680f\u4e0d\u5b58\u5728"));
        this.subjectItems.deleteBySubjectUid(uid);
        this.subjects.delete(s);
        this.cache.bumpVersion("subjects");
    }

    @Transactional
    public SubjectItem addSubjectItem(String subjectUid, Integer blogOid) {
        if (blogOid == null) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8bf7\u6307\u5b9a\u8981\u52a0\u5165\u7684\u6587\u7ae0 oid");
        }
        Subject subject = (Subject)this.subjects.findById(subjectUid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u4e13\u680f\u4e0d\u5b58\u5728"));
        Blog blog = (Blog)this.blogs.findById(blogOid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728"));
        if (this.subjectItems.existsItem(subject.uid, blog.uid)) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8fd9\u7bc7\u6587\u7ae0\u5df2\u5728\u8be5\u4e13\u680f\u4e2d");
        }
        int maxSort = this.subjectItems.findBySubjectUidOrderBySortAsc(subject.uid).stream().mapToInt(i -> i.sort == null ? 0 : i.sort).max().orElse(0);
        SubjectItem item = new SubjectItem();
        item.uid = AdminService.newUid();
        item.subject_uid = subject.uid;
        item.blog_uid = blog.uid;
        item.sort = maxSort + 1;
        SubjectItem saved = (SubjectItem)this.subjectItems.save(item);
        this.cache.bumpVersion("subjects");
        return saved;
    }

    @Transactional
    public void removeSubjectItem(String subjectUid, Integer blogOid) {
        if (blogOid == null) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8bf7\u6307\u5b9a\u8981\u79fb\u51fa\u7684\u6587\u7ae0 oid");
        }
        this.subjects.findById(subjectUid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u4e13\u680f\u4e0d\u5b58\u5728"));
        Blog blog = (Blog)this.blogs.findById(blogOid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728"));
        List<SubjectItem> found = this.subjectItems.findByBlogUid(blog.uid).stream().filter(i -> subjectUid.equals(i.subject_uid)).toList();
        if (found.isEmpty()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u8fd9\u7bc7\u6587\u7ae0\u4e0d\u5728\u8be5\u4e13\u680f\u4e2d");
        }
        this.subjectItems.deleteAll(found);
        this.cache.bumpVersion("subjects");
    }

    @Transactional
    public void removeSubjectItemByUid(String subjectUid, String itemUid) {
        SubjectItem item = (SubjectItem)this.subjectItems.findById(itemUid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u4e13\u680f\u6761\u76ee\u4e0d\u5b58\u5728"));
        if (!subjectUid.equals(item.subject_uid)) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u8fd9\u6761\u4e0d\u5728\u8be5\u4e13\u680f\u4e2d");
        }
        this.subjectItems.delete(item);
        this.cache.bumpVersion("subjects");
    }

    public PageResponse<AdminQuestionItem> listAdminQuestions(String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        Page<Question> result = this.questions.findAdmin(kw, (Pageable)PageRequest.of((int)(safePage - 1), (int)safeSize));
        HashMap<String, Long> replyCounts = new HashMap<String, Long>();
        for (Object[] row : this.comments.countGroupedByQuestionUid()) {
            replyCounts.put((String)row[0], (Long)row[1]);
        }
        HashMap<String, String> names = new HashMap<String, String>();
        for (User u : this.users.findAll()) {
            names.put(u.uid, u.nick_name != null && !u.nick_name.isBlank() ? u.nick_name : u.username);
        }
        return new PageResponse(result.getContent().stream().map(q -> new AdminQuestionItem(q.uid, q.oid, q.title, q.user_uid, names.getOrDefault(q.user_uid, "\u533f\u540d"), replyCounts.getOrDefault(q.uid, 0L).longValue(), q.create_time, q.status)).collect(Collectors.toList()), result.getTotalElements(), safePage, safeSize);
    }

    public Question getAdminQuestion(String id) {
        return this.findQuestion(id);
    }

    @Transactional
    public Question updateQuestion(String id, QuestionRequest req) {
        Question q = this.findQuestion(id);
        if (req != null && req.title() != null) {
            if (req.title().isBlank()) {
                throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u95ee\u9898\u6807\u9898\u4e0d\u80fd\u4e3a\u7a7a");
            }
            q.title = req.title().trim();
        }
        if (req != null && req.content() != null) {
            q.content = req.content();
        }
        q.update_time = LocalDateTime.now();
        return (Question)this.questions.save(q);
    }

    @Transactional
    public void deleteQuestion(String id) {
        Question q = this.findQuestion(id);
        this.comments.deleteByQuestion(q.oid, q.uid);
        this.questions.delete(q);
    }

    private Question findQuestion(String id) {
        if (id == null || id.isBlank()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u95ee\u9898\u4e0d\u5b58\u5728");
        }
        String trimmed = id.trim();
        if (trimmed.matches("\\d+")) {
            return (Question)this.questions.findByOid(Integer.valueOf(trimmed)).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u95ee\u9898\u4e0d\u5b58\u5728"));
        }
        return (Question)this.questions.findById(trimmed).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u95ee\u9898\u4e0d\u5b58\u5728"));
    }

    public PageResponse<AdminPictureItem> listAdminPictures(String sortUid, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String su = sortUid == null || sortUid.isBlank() ? null : sortUid.trim();
        Page<Picture> result = this.pictures.findAdmin(su, (Pageable)PageRequest.of((int)(safePage - 1), (int)safeSize));
        HashMap<String, String> sortNames = new HashMap<String, String>();
        for (PictureSort s : this.pictureSorts.findAll()) {
            sortNames.put(s.uid, s.name);
        }
        return new PageResponse(result.getContent().stream().map(p -> new AdminPictureItem(p.uid, p.pic_name, p.file_uid, p.sort_uid, p.sort_uid == null ? null : (String)sortNames.get(p.sort_uid), p.url, p.url == null || p.url.isBlank(), p.create_time, p.status)).collect(Collectors.toList()), result.getTotalElements(), safePage, safeSize);
    }

    @Transactional
    public void deletePicture(String uid) {
        Picture p = (Picture)this.pictures.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u56fe\u7247\u4e0d\u5b58\u5728"));
        this.pictures.delete(p);
    }

    public List<PictureSort> listPictureSorts() {
        return this.pictureSorts.findAllOrdered();
    }

    public String defaultPictureSortUid() {
        List all = this.pictureSorts.findAllOrdered();
        return all.isEmpty() ? null : ((PictureSort)all.get((int)0)).uid;
    }

    @Transactional
    public PictureSort createPictureSort(PictureSortRequest req) {
        AdminService.requireName((String)(req == null ? null : req.name()), (String)"\u5206\u7c7b\u540d");
        PictureSort s = new PictureSort();
        s.uid = AdminService.newUid();
        s.name = req.name().trim();
        s.sort = req.sort() == null ? 0 : req.sort();
        s.status = 1;
        s.create_time = LocalDateTime.now();
        return (PictureSort)this.pictureSorts.save(s);
    }

    @Transactional
    public PictureSort updatePictureSort(String uid, PictureSortRequest req) {
        AdminService.requireName((String)(req == null ? null : req.name()), (String)"\u5206\u7c7b\u540d");
        PictureSort s = (PictureSort)this.pictureSorts.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u56fe\u7247\u5206\u7c7b\u4e0d\u5b58\u5728"));
        s.name = req.name().trim();
        if (req.sort() != null) {
            s.sort = req.sort();
        }
        s.update_time = LocalDateTime.now();
        return (PictureSort)this.pictureSorts.save(s);
    }

    @Transactional
    public void deletePictureSort(String uid) {
        PictureSort s = (PictureSort)this.pictureSorts.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u56fe\u7247\u5206\u7c7b\u4e0d\u5b58\u5728"));
        long used = this.pictures.countBySortUid(uid);
        if (used > 0L) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8be5\u5206\u7c7b\u4e0b\u8fd8\u6709 " + used + " \u5f20\u56fe\u7247\uff0c\u8bf7\u5148\u628a\u8fd9\u4e9b\u56fe\u7247\u79fb\u5230\u522b\u7684\u5206\u7c7b\u6216\u5220\u9664");
        }
        this.pictureSorts.delete(s);
    }

    public PageResponse<AdminUserItem> listAdminUsers(String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        Page<User> result = this.users.searchAdmin(kw, (Pageable)PageRequest.of((int)(safePage - 1), (int)safeSize));
        return new PageResponse(result.getContent().stream().map(u -> new AdminUserItem(u.uid, u.username, u.nick_name, u.status, AuthService.isLegacyHash((String)u.password_hash), u.source, u.create_time)).collect(Collectors.toList()), result.getTotalElements(), safePage, safeSize);
    }

    @Transactional
    public AdminUserItem setUserStatus(String uid, Integer status) {
        if (status == null || status != 0 && status != 1) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "status \u53ea\u80fd\u662f 0\uff08\u7981\u7528\uff09\u6216 1\uff08\u6b63\u5e38\uff09");
        }
        User u = (User)this.users.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u7528\u6237\u4e0d\u5b58\u5728"));
        u.status = status;
        this.users.save(u);
        if (status == 0) {
            this.tokens.revokeAllForUser(uid);
        }
        return new AdminUserItem(u.uid, u.username, u.nick_name, u.status, AuthService.isLegacyHash((String)u.password_hash), u.source, u.create_time);
    }
}

