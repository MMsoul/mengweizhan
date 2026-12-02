/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.controller.CommunityController
 *  com.mengweizhan.blog.dto.CommentRequest
 *  com.mengweizhan.blog.dto.CommentView
 *  com.mengweizhan.blog.dto.PageResponse
 *  com.mengweizhan.blog.entity.Question
 *  com.mengweizhan.blog.repository.CommentRepository
 *  com.mengweizhan.blog.repository.QuestionRepository
 *  com.mengweizhan.blog.service.AuthService
 *  com.mengweizhan.blog.service.CommentService
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.PageRequest
 *  org.springframework.data.domain.Pageable
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestHeader
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 *  org.springframework.web.server.ResponseStatusException
 */
package com.mengweizhan.blog.controller;

import com.mengweizhan.blog.dto.CommentRequest;
import com.mengweizhan.blog.dto.CommentView;
import com.mengweizhan.blog.dto.PageResponse;
import com.mengweizhan.blog.entity.Question;
import com.mengweizhan.blog.repository.CommentRepository;
import com.mengweizhan.blog.repository.QuestionRepository;
import com.mengweizhan.blog.service.AuthService;
import com.mengweizhan.blog.service.CommentService;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value={"/api"})
public class CommunityController {
    private final QuestionRepository questions;
    private final CommentRepository comments;
    private final CommentService commentService;
    private final AuthService auth;

    public CommunityController(QuestionRepository questions, CommentRepository comments, CommentService commentService, AuthService auth) {
        this.questions = questions;
        this.comments = comments;
        this.commentService = commentService;
        this.auth = auth;
    }

    @GetMapping(value={"/questions"})
    public PageResponse<Question> questions(@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<Question> result = this.questions.findByStatus(Integer.valueOf(1), (Pageable)PageRequest.of((int)(safePage - 1), (int)safeSize));
        return new PageResponse(result.getContent(), result.getTotalElements(), safePage, safeSize);
    }

    @GetMapping(value={"/questions/{id}"})
    public Question question(@PathVariable String id) {
        Optional<Question> q = this.questions.findById(id);
        if (q.isEmpty() && id.matches("\\d+")) {
            q = this.questions.findByOid(Integer.valueOf(id));
        }
        return (Question)q.orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u95ee\u7b54\u4e0d\u5b58\u5728"));
    }

    @GetMapping(value={"/comments"})
    public List<CommentView> comments(@RequestParam int blogOid) {
        return this.commentService.listPublicComments(blogOid);
    }

    @PostMapping(value={"/comments"})
    public CommentView postComment(@RequestBody CommentRequest req, @RequestHeader(value="Authorization", required=false) String authHeader) {
        String userUid = this.auth.requireUid(authHeader);
        return this.commentService.postComment(userUid, req);
    }
}

