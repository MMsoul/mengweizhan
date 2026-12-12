/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.controller.AdminController
 *  com.mengweizhan.blog.dto.AdminBlogItem
 *  com.mengweizhan.blog.dto.AdminCommentItem
 *  com.mengweizhan.blog.dto.AdminPictureItem
 *  com.mengweizhan.blog.dto.AdminQuestionItem
 *  com.mengweizhan.blog.dto.AdminUserItem
 *  com.mengweizhan.blog.dto.BlogDetail
 *  com.mengweizhan.blog.dto.BlogRequest
 *  com.mengweizhan.blog.dto.PageResponse
 *  com.mengweizhan.blog.dto.PictureSortRequest
 *  com.mengweizhan.blog.dto.QuestionRequest
 *  com.mengweizhan.blog.dto.ResetPasswordResponse
 *  com.mengweizhan.blog.dto.SortRequest
 *  com.mengweizhan.blog.dto.StatusRequest
 *  com.mengweizhan.blog.dto.SubjectItemRequest
 *  com.mengweizhan.blog.dto.SubjectRequest
 *  com.mengweizhan.blog.dto.TagRequest
 *  com.mengweizhan.blog.dto.UploadResponse
 *  com.mengweizhan.blog.entity.BlogSort
 *  com.mengweizhan.blog.entity.Picture
 *  com.mengweizhan.blog.entity.PictureSort
 *  com.mengweizhan.blog.entity.Question
 *  com.mengweizhan.blog.entity.Subject
 *  com.mengweizhan.blog.entity.SubjectItem
 *  com.mengweizhan.blog.entity.Tag
 *  com.mengweizhan.blog.repository.PictureRepository
 *  com.mengweizhan.blog.repository.QuestionRepository
 *  com.mengweizhan.blog.service.AdminService
 *  com.mengweizhan.blog.service.AuthService
 *  com.mengweizhan.blog.service.BlogService
 *  com.mengweizhan.blog.service.CommentService
 *  jakarta.servlet.http.HttpServletRequest
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PatchMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 *  org.springframework.web.multipart.MultipartFile
 *  org.springframework.web.server.ResponseStatusException
 */
package com.mengweizhan.blog.controller;

import com.mengweizhan.blog.dto.AdminBlogItem;
import com.mengweizhan.blog.dto.AdminCommentItem;
import com.mengweizhan.blog.dto.AdminPictureItem;
import com.mengweizhan.blog.dto.AdminQuestionItem;
import com.mengweizhan.blog.dto.AdminUserItem;
import com.mengweizhan.blog.dto.BlogDetail;
import com.mengweizhan.blog.dto.BlogRequest;
import com.mengweizhan.blog.dto.PageResponse;
import com.mengweizhan.blog.dto.PictureSortRequest;
import com.mengweizhan.blog.dto.QuestionRequest;
import com.mengweizhan.blog.dto.ResetPasswordResponse;
import com.mengweizhan.blog.dto.SortRequest;
import com.mengweizhan.blog.dto.StatusRequest;
import com.mengweizhan.blog.dto.SubjectItemRequest;
import com.mengweizhan.blog.dto.SubjectRequest;
import com.mengweizhan.blog.dto.TagRequest;
import com.mengweizhan.blog.dto.UploadResponse;
import com.mengweizhan.blog.entity.BlogSort;
import com.mengweizhan.blog.entity.Picture;
import com.mengweizhan.blog.entity.PictureSort;
import com.mengweizhan.blog.entity.Question;
import com.mengweizhan.blog.entity.Subject;
import com.mengweizhan.blog.entity.SubjectItem;
import com.mengweizhan.blog.entity.Tag;
import com.mengweizhan.blog.repository.PictureRepository;
import com.mengweizhan.blog.repository.QuestionRepository;
import com.mengweizhan.blog.service.AdminService;
import com.mengweizhan.blog.service.AuthService;
import com.mengweizhan.blog.service.BlogService;
import com.mengweizhan.blog.service.CommentService;
import com.mengweizhan.blog.service.OssStorageService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value={"/api/admin"})
public class AdminController {
    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "svg");
    private final BlogService blogs;
    private final AdminService admin;
    private final CommentService commentService;
    private final AuthService auth;
    private final PictureRepository pictures;
    private final QuestionRepository questions;
    private final OssStorageService ossStorage;
    private final String uploadDir;

    public AdminController(BlogService blogs, AdminService admin, CommentService commentService, AuthService auth, PictureRepository pictures, QuestionRepository questions, OssStorageService ossStorage, @Value(value="${app.upload-dir:./uploads}") String uploadDir) {
        this.blogs = blogs;
        this.admin = admin;
        this.commentService = commentService;
        this.auth = auth;
        this.pictures = pictures;
        this.questions = questions;
        this.ossStorage = ossStorage;
        this.uploadDir = uploadDir;
    }

    @GetMapping(value={"/blogs"})
    public PageResponse<AdminBlogItem> listBlogs(@RequestParam(required=false) Integer status, @RequestParam(required=false) String keyword, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size) {
        return this.blogs.listAdminBlogs(status, keyword, page, size);
    }

    @GetMapping(value={"/blogs/{oid}"})
    public BlogDetail blogDetail(@PathVariable int oid) {
        return this.blogs.getBlogForAdmin(oid);
    }

    @PutMapping(value={"/blogs/{oid}"})
    public BlogDetail updateBlog(@PathVariable int oid, @RequestBody BlogRequest req, HttpServletRequest request) {
        String adminUid = (String)request.getAttribute("adminUid");
        BlogRequest withOid = new BlogRequest(Integer.valueOf(oid), req.title(), req.summary(), req.content(), req.tag_uids(), req.file_uid(), req.status(), req.blog_sort_uid(), req.author(), req.is_original(), req.level(), req.open_comment(), req.type(), req.outside_link());
        return this.blogs.saveBlog(withOid, adminUid);
    }

    @PatchMapping(value={"/blogs/{oid}/status"})
    public BlogDetail setBlogStatus(@PathVariable int oid, @RequestBody StatusRequest req) {
        return this.blogs.setBlogStatus(oid, req == null ? null : req.status());
    }

    @DeleteMapping(value={"/blogs/{oid}"})
    public ResponseEntity<Void> deleteBlog(@PathVariable int oid) {
        this.blogs.deleteBlog(oid);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value={"/sorts"})
    public BlogSort createSort(@RequestBody SortRequest req) {
        return this.admin.createSort(req);
    }

    @PutMapping(value={"/sorts/{uid}"})
    public BlogSort updateSort(@PathVariable String uid, @RequestBody SortRequest req) {
        return this.admin.updateSort(uid, req);
    }

    @DeleteMapping(value={"/sorts/{uid}"})
    public ResponseEntity<Void> deleteSort(@PathVariable String uid) {
        this.admin.deleteSort(uid);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value={"/tags"})
    public Tag createTag(@RequestBody TagRequest req) {
        return this.admin.createTag(req);
    }

    @PutMapping(value={"/tags/{uid}"})
    public Tag updateTag(@PathVariable String uid, @RequestBody TagRequest req) {
        return this.admin.updateTag(uid, req);
    }

    @DeleteMapping(value={"/tags/{uid}"})
    public ResponseEntity<Void> deleteTag(@PathVariable String uid) {
        this.admin.deleteTag(uid);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value={"/subjects"})
    public Subject createSubject(@RequestBody SubjectRequest req) {
        return this.admin.createSubject(req);
    }

    @PutMapping(value={"/subjects/{uid}"})
    public Subject updateSubject(@PathVariable String uid, @RequestBody SubjectRequest req) {
        return this.admin.updateSubject(uid, req);
    }

    @DeleteMapping(value={"/subjects/{uid}"})
    public ResponseEntity<Void> deleteSubject(@PathVariable String uid) {
        this.admin.deleteSubject(uid);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value={"/subjects/{uid}/items"})
    public SubjectItem addSubjectItem(@PathVariable String uid, @RequestBody SubjectItemRequest req) {
        return this.admin.addSubjectItem(uid, req == null ? null : req.blog_oid());
    }

    @DeleteMapping(value={"/subjects/{uid}/items/{oid}"})
    public ResponseEntity<Void> removeSubjectItem(@PathVariable String uid, @PathVariable int oid) {
        this.admin.removeSubjectItem(uid, Integer.valueOf(oid));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(value={"/subjects/{uid}/items/by-uid/{itemUid}"})
    public ResponseEntity<Void> removeSubjectItemByUid(@PathVariable String uid, @PathVariable String itemUid) {
        this.admin.removeSubjectItemByUid(uid, itemUid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value={"/comments"})
    public PageResponse<AdminCommentItem> listComments(@RequestParam(required=false) Integer blogOid, @RequestParam(required=false) String questionId, @RequestParam(required=false) String source, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size) {
        return this.commentService.listAdminComments(blogOid, questionId, source, page, size);
    }

    @DeleteMapping(value={"/comments/{id}"})
    public ResponseEntity<Void> deleteComment(@PathVariable String id) {
        this.commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value={"/questions"})
    public PageResponse<AdminQuestionItem> listQuestions(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size) {
        return this.admin.listAdminQuestions(keyword, page, size);
    }

    @GetMapping(value={"/questions/{id}"})
    public Question questionDetail(@PathVariable String id) {
        return this.admin.getAdminQuestion(id);
    }

    @PutMapping(value={"/questions/{id}"})
    public Question updateQuestion(@PathVariable String id, @RequestBody QuestionRequest req) {
        return this.admin.updateQuestion(id, req);
    }

    @DeleteMapping(value={"/questions/{id}"})
    public ResponseEntity<Void> deleteQuestion(@PathVariable String id) {
        this.admin.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value={"/pictures"})
    public PageResponse<AdminPictureItem> listPictures(@RequestParam(required=false) String sortUid, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size) {
        return this.admin.listAdminPictures(sortUid, page, size);
    }

    @DeleteMapping(value={"/pictures/{uid}"})
    public ResponseEntity<Void> deletePicture(@PathVariable String uid) {
        this.admin.deletePicture(uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value={"/picture-sorts"})
    public List<PictureSort> listPictureSorts() {
        return this.admin.listPictureSorts();
    }

    @PostMapping(value={"/picture-sorts"})
    public PictureSort createPictureSort(@RequestBody PictureSortRequest req) {
        return this.admin.createPictureSort(req);
    }

    @PutMapping(value={"/picture-sorts/{uid}"})
    public PictureSort updatePictureSort(@PathVariable String uid, @RequestBody PictureSortRequest req) {
        return this.admin.updatePictureSort(uid, req);
    }

    @DeleteMapping(value={"/picture-sorts/{uid}"})
    public ResponseEntity<Void> deletePictureSort(@PathVariable String uid) {
        this.admin.deletePictureSort(uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value={"/users"})
    public PageResponse<AdminUserItem> listUsers(@RequestParam(required=false) String keyword, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size) {
        return this.admin.listAdminUsers(keyword, page, size);
    }

    @PatchMapping(value={"/users/{uid}/status"})
    public AdminUserItem setUserStatus(@PathVariable String uid, @RequestBody StatusRequest req) {
        return this.admin.setUserStatus(uid, req == null ? null : req.status());
    }

    @PostMapping(value={"/users/{uid}/reset-password"})
    public ResetPasswordResponse resetPassword(@PathVariable String uid, HttpServletRequest request) {
        String adminUid = (String)request.getAttribute("adminUid");
        return new ResetPasswordResponse(this.auth.resetPassword(adminUid, uid));
    }

    @PostMapping(value={"/blogs"})
    public BlogDetail saveBlog(@RequestBody BlogRequest req, HttpServletRequest request) {
        String adminUid = (String)request.getAttribute("adminUid");
        return this.blogs.saveBlog(req, adminUid);
    }

    @PostMapping(value={"/questions"})
    public Question askQuestion(@RequestBody QuestionRequest req, HttpServletRequest request) {
        if (req == null || req.title() == null || req.title().isBlank()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u95ee\u9898\u6807\u9898\u4e0d\u80fd\u4e3a\u7a7a");
        }
        String userUid = (String)request.getAttribute("adminUid");
        Question q = new Question();
        q.uid = UUID.randomUUID().toString().replace("-", "");
        q.title = req.title().trim();
        q.content = req.content();
        q.user_uid = userUid;
        q.create_time = LocalDateTime.now();
        q.status = 1;
        return (Question)this.questions.save(q);
    }

    @PostMapping(value={"/upload"})
    public UploadResponse upload(@RequestParam(value="file") MultipartFile file) {
        String ext;
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u6587\u4ef6\u4e3a\u7a7a");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String string = ext = original.contains(".") ? original.substring(original.lastIndexOf(46) + 1).toLowerCase() : "";
        if (!ALLOWED_EXT.contains(ext)) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u53ea\u5141\u8bb8\u4e0a\u4f20\u56fe\u7247\uff1ajpg/jpeg/png/gif/webp/svg");
        }
        String subdir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        String url;
        if (this.ossStorage.isEnabled()) {
            try {
                url = this.ossStorage.upload("uploads/" + subdir + "/" + fileName, file.getBytes(), ext);
            }
            catch (IOException e) {
                log.error("上传图片到 OSS 失败", (Throwable)e);
                throw new ResponseStatusException((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR, "上传图片到 OSS 失败");
            }
        } else {
        Path dir = Paths.get(this.uploadDir, subdir);
        Path target = dir.resolve(fileName);
        try {
            Files.createDirectories(dir, new FileAttribute[0]);
            file.transferTo(target);
        }
        catch (IOException e) {
            log.error("\u4fdd\u5b58\u4e0a\u4f20\u6587\u4ef6\u5931\u8d25", (Throwable)e);
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR, "\u4fdd\u5b58\u6587\u4ef6\u5931\u8d25");
        }
        url = "/uploads/" + subdir + "/" + fileName;
        }
        String picUid = UUID.randomUUID().toString().replace("-", "");
        try {
            Picture pic = new Picture();
            pic.uid = picUid;
            pic.url = url;
            pic.pic_name = original;
            pic.sort_uid = this.admin.defaultPictureSortUid();
            pic.status = 1;
            pic.create_time = LocalDateTime.now();
            this.pictures.save(pic);
        }
        catch (Exception e) {
            log.warn("\u56fe\u7247\u8bb0\u5f55\u5165\u5e93\u5931\u8d25 url={}\uff1a{}", url, e.getMessage());
        }
        return new UploadResponse(url, fileName, file.getSize(), picUid);
    }
}

