/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.AdminCommentItem
 *  com.mengweizhan.blog.dto.CommentRequest
 *  com.mengweizhan.blog.dto.CommentView
 *  com.mengweizhan.blog.dto.PageResponse
 *  com.mengweizhan.blog.entity.Blog
 *  com.mengweizhan.blog.entity.Comment
 *  com.mengweizhan.blog.entity.Question
 *  com.mengweizhan.blog.entity.User
 *  com.mengweizhan.blog.repository.BlogRepository
 *  com.mengweizhan.blog.repository.CommentRepository
 *  com.mengweizhan.blog.repository.QuestionRepository
 *  com.mengweizhan.blog.repository.UserRepository
 *  com.mengweizhan.blog.service.BlogService
 *  com.mengweizhan.blog.service.CommentService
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

import com.mengweizhan.blog.dto.AdminCommentItem;
import com.mengweizhan.blog.dto.CommentRequest;
import com.mengweizhan.blog.dto.CommentView;
import com.mengweizhan.blog.dto.PageResponse;
import com.mengweizhan.blog.entity.Blog;
import com.mengweizhan.blog.entity.Comment;
import com.mengweizhan.blog.entity.Question;
import com.mengweizhan.blog.entity.User;
import com.mengweizhan.blog.repository.BlogRepository;
import com.mengweizhan.blog.repository.CommentRepository;
import com.mengweizhan.blog.repository.QuestionRepository;
import com.mengweizhan.blog.repository.UserRepository;
import com.mengweizhan.blog.service.BlogService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class CommentService {
    private static final int MAX_CONTENT_LEN = 2000;
    private final CommentRepository comments;
    private final BlogRepository blogs;
    private final QuestionRepository questions;
    private final UserRepository users;
    private final CacheService cache;

    public CommentService(CommentRepository comments, BlogRepository blogs, QuestionRepository questions, UserRepository users, CacheService cache) {
        this.comments = comments;
        this.blogs = blogs;
        this.questions = questions;
        this.users = users;
        this.cache = cache;
    }

    private static String newUid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static String displayName(User u) {
        if (u == null) {
            return "\u533f\u540d";
        }
        if (u.nick_name != null && !u.nick_name.isBlank()) {
            return u.nick_name;
        }
        if (u.username != null && !u.username.isBlank()) {
            return u.username;
        }
        return "\u533f\u540d";
    }

    @Transactional
    public CommentView postComment(String userUid, CommentRequest req) {
        if (req == null || req.content() == null || req.content().isBlank()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8bc4\u8bba\u5185\u5bb9\u4e0d\u80fd\u4e3a\u7a7a");
        }
        String content = req.content().trim();
        if (content.length() > 2000) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8bc4\u8bba\u6700\u591a 2000 \u5b57");
        }
        int targets = (req.blog_oid() != null ? 1 : 0) + (req.question_oid() != null ? 1 : 0) + (req.question_uid() != null && !req.question_uid().isBlank() ? 1 : 0);
        if (targets != 1) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u8bf7\u6307\u5b9a\u8981\u8bc4\u8bba\u7684\u6587\u7ae0\u6216\u95ee\u9898");
        }
        Comment c = new Comment();
        c.uid = CommentService.newUid();
        c.user_uid = userUid;
        c.content = content;
        c.status = 1;
        c.create_time = LocalDateTime.now();
        if (req.blog_oid() != null) {
            Blog blog = (Blog)this.blogs.findById(req.blog_oid()).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728"));
            if (!BlogService.isPublished((Blog)blog)) {
                throw new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u6587\u7ae0\u4e0d\u5b58\u5728");
            }
            c.blog_oid = blog.oid;
            c.source = "BLOG_INFO";
            this.comments.save(c);
            blog.comment_count = this.comments.countByBlogOid(blog.oid);
            this.blogs.save(blog);
            this.cache.bumpVersion("blogs");
        } else {
            Question q = this.resolveQuestion(req.question_oid(), req.question_uid());
            c.question_oid = q.oid;
            c.question_uid = q.uid;
            c.source = "QUESTION_INFO";
            this.comments.save(c);
            q.reply_count = this.comments.countByQuestionUid(q.uid);
            this.questions.save(q);
        }
        return CommentService.toView((Comment)c, (String)CommentService.displayName((User)this.users.findById(userUid).orElse(null)));
    }

    private Question resolveQuestion(Integer oid, String uid) {
        if (oid != null) {
            return (Question)this.questions.findByOid(oid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u95ee\u9898\u4e0d\u5b58\u5728"));
        }
        return (Question)this.questions.findById(uid.trim()).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u95ee\u9898\u4e0d\u5b58\u5728"));
    }

    public List<CommentView> listPublicComments(int blogOid) {
        if (!this.blogs.isPublishedByOid(blogOid)) {
            return List.of();
        }
        List<Comment> list = this.comments.findByBlogOidAndStatusOrderByCreateTimeDesc(Integer.valueOf(blogOid), Integer.valueOf(1));
        if (list.isEmpty()) {
            return List.of();
        }
        Map names = this.userNames();
        return list.stream().map(c -> CommentService.toView((Comment)c, (String)(String) names.getOrDefault(c.user_uid, "\u533f\u540d"))).collect(Collectors.toList());
    }

    public PageResponse<AdminCommentItem> listAdminComments(Integer blogOid, String questionId, String source, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Integer questionOid = this.resolveQuestionOid(questionId);
        if (questionId != null && !questionId.isBlank() && questionOid == null) {
            return new PageResponse(List.of(), 0L, safePage, safeSize);
        }
        String src = source == null || source.isBlank() ? null : source.trim();
        Page<Comment> result = this.comments.findAdmin(blogOid, questionOid, src, (Pageable)PageRequest.of((int)(safePage - 1), (int)safeSize));
        Map names = this.userNames();
        HashMap<Integer, String> blogTitles = new HashMap<Integer, String>();
        for (Blog b : this.blogs.findAll()) {
            blogTitles.put(b.oid, b.title);
        }
        HashMap<Integer, String> questionTitles = new HashMap<Integer, String>();
        for (Question q : this.questions.findAll()) {
            questionTitles.put(q.oid, q.title);
        }
        return new PageResponse(result.getContent().stream().map(c -> new AdminCommentItem(c.uid, c.content, c.user_uid, (String) names.getOrDefault(c.user_uid, "\u533f\u540d"), c.source, c.blog_oid, c.blog_oid == null ? null : (String)blogTitles.get(c.blog_oid), c.question_oid, c.question_oid == null ? null : (String)questionTitles.get(c.question_oid), c.create_time, c.status)).collect(Collectors.toList()), result.getTotalElements(), safePage, safeSize);
    }

    @Transactional
    public void deleteComment(String uid) {
        Comment c = (Comment)this.comments.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u8bc4\u8bba\u4e0d\u5b58\u5728"));
        Integer blogOid = c.blog_oid;
        String questionUid = c.question_uid;
        Integer questionOid = c.question_oid;
        this.comments.delete(c);
        if (blogOid != null) {
            this.blogs.findById(blogOid).ifPresent(b -> {
                b.comment_count = this.comments.countByBlogOid(blogOid);
                this.blogs.save(b);
            });
            this.cache.bumpVersion("blogs");
        }
        if (questionUid != null) {
            this.questions.findById(questionUid).ifPresent(q -> {
                q.reply_count = this.comments.countByQuestionUid(questionUid);
                this.questions.save(q);
            });
        } else if (questionOid != null) {
            this.questions.findByOid(questionOid).ifPresent(q -> {
                q.reply_count = this.comments.countByQuestionOid(questionOid);
                this.questions.save(q);
            });
        }
    }

    private Integer resolveQuestionOid(String questionId) {
        if (questionId == null || questionId.isBlank()) {
            return null;
        }
        String id = questionId.trim();
        if (id.matches("\\d+")) {
            return Integer.valueOf(id);
        }
        return this.questions.findById(id).map(q -> q.oid).orElse(null);
    }

    private Map<String, String> userNames() {
        HashMap<String, String> names = new HashMap<String, String>();
        for (User u : this.users.findAll()) {
            names.put(u.uid, CommentService.displayName((User)u));
        }
        return names;
    }

    private static CommentView toView(Comment c, String userName) {
        return new CommentView(c.uid, c.blog_oid, c.question_oid, c.user_uid, userName, c.content, c.create_time, c.status);
    }
}

