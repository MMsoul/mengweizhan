/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.AdminStats
 *  com.mengweizhan.blog.dto.BlogLinkRequest
 *  com.mengweizhan.blog.dto.PageResponse
 *  com.mengweizhan.blog.dto.SettingsRequest
 *  com.mengweizhan.blog.dto.SettingsResponse
 *  com.mengweizhan.blog.dto.TopPage
 *  com.mengweizhan.blog.dto.VisitItem
 *  com.mengweizhan.blog.dto.VisitStats
 *  com.mengweizhan.blog.entity.Blog
 *  com.mengweizhan.blog.entity.BlogLink
 *  com.mengweizhan.blog.entity.SysLog
 *  com.mengweizhan.blog.entity.WebConfig
 *  com.mengweizhan.blog.entity.WebVisit
 *  com.mengweizhan.blog.repository.BlogLinkRepository
 *  com.mengweizhan.blog.repository.BlogRepository
 *  com.mengweizhan.blog.repository.CommentRepository
 *  com.mengweizhan.blog.repository.PictureRepository
 *  com.mengweizhan.blog.repository.QuestionRepository
 *  com.mengweizhan.blog.repository.SysLogRepository
 *  com.mengweizhan.blog.repository.UserRepository
 *  com.mengweizhan.blog.repository.WebConfigRepository
 *  com.mengweizhan.blog.repository.WebVisitRepository
 *  com.mengweizhan.blog.service.AdminService
 *  com.mengweizhan.blog.service.BlogService
 *  com.mengweizhan.blog.service.CommentService
 *  com.mengweizhan.blog.service.SettingsService
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.PageRequest
 *  org.springframework.data.domain.Pageable
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.stereotype.Service
 *  org.springframework.web.server.ResponseStatusException
 */
package com.mengweizhan.blog.service;

import com.mengweizhan.blog.dto.AdminStats;
import com.mengweizhan.blog.dto.BlogLinkRequest;
import com.mengweizhan.blog.dto.PageResponse;
import com.mengweizhan.blog.dto.SettingsRequest;
import com.mengweizhan.blog.dto.SettingsResponse;
import com.mengweizhan.blog.dto.TopPage;
import com.mengweizhan.blog.dto.VisitItem;
import com.mengweizhan.blog.dto.VisitStats;
import com.mengweizhan.blog.entity.Blog;
import com.mengweizhan.blog.entity.BlogLink;
import com.mengweizhan.blog.entity.SysLog;
import com.mengweizhan.blog.entity.WebConfig;
import com.mengweizhan.blog.entity.WebVisit;
import com.mengweizhan.blog.repository.BlogLinkRepository;
import com.mengweizhan.blog.repository.BlogRepository;
import com.mengweizhan.blog.repository.CommentRepository;
import com.mengweizhan.blog.repository.PictureRepository;
import com.mengweizhan.blog.repository.QuestionRepository;
import com.mengweizhan.blog.repository.SysLogRepository;
import com.mengweizhan.blog.repository.UserRepository;
import com.mengweizhan.blog.repository.WebConfigRepository;
import com.mengweizhan.blog.repository.WebVisitRepository;
import com.mengweizhan.blog.service.AdminService;
import com.mengweizhan.blog.service.BlogService;
import com.mengweizhan.blog.service.CommentService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/*
 * Exception performing whole class analysis ignored.
 */
@Service
public class SettingsService {
    private final WebConfigRepository webConfigs;
    private final BlogLinkRepository links;
    private final SysLogRepository sysLogs;
    private final WebVisitRepository visits;
    private final BlogRepository blogs;
    private final CommentRepository comments;
    private final QuestionRepository questions;
    private final UserRepository users;
    private final PictureRepository pictures;
    private final BlogService blogService;
    private final CommentService commentService;
    private final AdminService adminService;
    private final CacheService cache;

    public SettingsService(WebConfigRepository webConfigs, BlogLinkRepository links, SysLogRepository sysLogs, WebVisitRepository visits, BlogRepository blogs, CommentRepository comments, QuestionRepository questions, UserRepository users, PictureRepository pictures, BlogService blogService, CommentService commentService, AdminService adminService, CacheService cache) {
        this.webConfigs = webConfigs;
        this.links = links;
        this.sysLogs = sysLogs;
        this.visits = visits;
        this.blogs = blogs;
        this.comments = comments;
        this.questions = questions;
        this.users = users;
        this.pictures = pictures;
        this.blogService = blogService;
        this.commentService = commentService;
        this.adminService = adminService;
        this.cache = cache;
    }

    public WebConfig getOrCreateConfig() {
        return this.webConfigs.findById(1).orElseGet(() -> {
            WebConfig c = new WebConfig();
            c.id = 1;
            c.site_name = "\u68a6\u4f1f\u6808";
            c.summary = "\u4e13\u6ce8\u4e8e\u6280\u672f\u5206\u4eab\u7684\u793e\u533a\u5e73\u53f0";
            c.slogan = "\u5171\u540c\u5b66\u4e60 \u00b7 \u4e50\u4e8e\u5206\u4eab \u00b7 \u62e5\u62b1\u5f00\u6e90";
            c.about_me = "\u4e13\u6ce8\u6280\u672f\u5206\u4eab\uff1aJava \u540e\u7aef\u3001MySQL\u3001Redis \u9762\u8bd5\u7cfb\u5217\uff0cAI \u7f16\u7a0b\u5de5\u5177\u4e0e\u5efa\u7ad9\u624b\u8bb0\u3002";
            c.keyword = "\u68a6\u4f1f\u6808";
            c.author = "\u4f1f\u4f1f";
            c.record_num = "\u8c6bICP\u59072023004300\u53f7-1";
            c.update_time = LocalDateTime.now();
            return (WebConfig)this.webConfigs.save(c);
        });
    }

    public SettingsResponse publicSettings() {
        return this.cache.getCached("settings:public", SettingsResponse.class, java.time.Duration.ofMinutes(10L), () -> {
            WebConfig c = this.getOrCreateConfig();
            return new SettingsResponse(c.site_name, c.summary, c.slogan, c.about_me, c.keyword, c.author, c.record_num, c.email, c.github, c.gitee, this.links.findApprovedOrdered());
        });
    }

    public SettingsResponse updateSettings(SettingsRequest req) {
        WebConfig c = this.getOrCreateConfig();
        if (req == null) {
            return this.publicSettings();
        }
        if (req.site_name() != null) {
            c.site_name = req.site_name();
        }
        if (req.summary() != null) {
            c.summary = req.summary();
        }
        if (req.slogan() != null) {
            c.slogan = req.slogan();
        }
        if (req.about_me() != null) {
            c.about_me = req.about_me();
        }
        if (req.keyword() != null) {
            c.keyword = req.keyword();
        }
        if (req.author() != null) {
            c.author = req.author();
        }
        if (req.record_num() != null) {
            c.record_num = req.record_num();
        }
        if (req.email() != null) {
            c.email = req.email();
        }
        if (req.github() != null) {
            c.github = req.github();
        }
        if (req.gitee() != null) {
            c.gitee = req.gitee();
        }
        c.update_time = LocalDateTime.now();
        this.webConfigs.save(c);
        this.cache.evict("settings:public");
        return this.publicSettings();
    }

    public List<BlogLink> listLinks() {
        return this.links.findAllOrdered();
    }

    public BlogLink createLink(BlogLinkRequest req) {
        if (req == null || req.title() == null || req.title().isBlank()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u53cb\u94fe\u540d\u79f0\u4e0d\u80fd\u4e3a\u7a7a");
        }
        if (req.url() == null || req.url().isBlank()) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.BAD_REQUEST, "\u53cb\u94fe\u5730\u5740\u4e0d\u80fd\u4e3a\u7a7a");
        }
        BlogLink l = new BlogLink();
        l.uid = UUID.randomUUID().toString().replace("-", "");
        l.title = req.title().trim();
        l.summary = req.summary();
        l.url = req.url().trim();
        l.sort = req.sort() == null ? 0 : req.sort();
        l.status = req.status() == null ? 1 : req.status();
        l.link_status = req.link_status() == null ? 1 : req.link_status();
        l.click_count = 0;
        l.create_time = LocalDateTime.now();
        l.update_time = LocalDateTime.now();
        BlogLink saved = (BlogLink)this.links.save(l);
        this.cache.evict("settings:public");
        return saved;
    }

    public BlogLink updateLink(String uid, BlogLinkRequest req) {
        BlogLink l = (BlogLink)this.links.findById(uid).orElseThrow(() -> new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u53cb\u94fe\u4e0d\u5b58\u5728"));
        if (req == null) {
            return l;
        }
        if (req.title() != null) {
            l.title = req.title();
        }
        if (req.summary() != null) {
            l.summary = req.summary();
        }
        if (req.url() != null) {
            l.url = req.url();
        }
        if (req.sort() != null) {
            l.sort = req.sort();
        }
        if (req.status() != null) {
            l.status = req.status();
        }
        if (req.link_status() != null) {
            l.link_status = req.link_status();
        }
        l.update_time = LocalDateTime.now();
        BlogLink saved = (BlogLink)this.links.save(l);
        this.cache.evict("settings:public");
        return saved;
    }

    public void deleteLink(String uid) {
        if (!this.links.existsById(uid)) {
            throw new ResponseStatusException((HttpStatusCode)HttpStatus.NOT_FOUND, "\u53cb\u94fe\u4e0d\u5b58\u5728");
        }
        this.links.deleteById(uid);
        this.cache.evict("settings:public");
    }

    public AdminStats getStats() {
        LocalDate today = LocalDate.now();
        long visitsToday = this.visits.countBetween(today.atStartOfDay(), today.plusDays(1L).atStartOfDay());
        return new AdminStats(this.blogs.count(), this.blogs.countByStatus(Integer.valueOf(1)), this.blogs.countByStatus(Integer.valueOf(0)), this.comments.count(), this.questions.count(), this.users.count(), this.pictures.count(), visitsToday, this.blogService.listAdminBlogs(null, null, 1, 5).items(), this.commentService.listAdminComments(null, null, null, 1, 5).items(), this.adminService.listAdminQuestions(null, 1, 5).items());
    }

    public PageResponse<SysLog> listLogs(int page, int size) {
        Page<SysLog> p = this.sysLogs.findAllOrdered((Pageable)PageRequest.of((int)Math.max(0, page - 1), (int)SettingsService.clamp((int)size)));
        return new PageResponse(p.getContent(), p.getTotalElements(), page, size);
    }

    public PageResponse<VisitItem> listVisits(int page, int size, String q, String range, boolean includeAdmin) {
        String keyword = q == null || q.isBlank() ? null : q.trim();
        LocalDateTime[] window = SettingsService.rangeWindow((String)range);
        Page<WebVisit> p = this.visits.findFiltered(keyword, window[0], window[1], includeAdmin, (Pageable)PageRequest.of((int)Math.max(0, page - 1), (int)SettingsService.clamp((int)size)));
        Map titles = this.resolveTitles(p.getContent().stream().map(v -> v.behavior).toList());
        List<VisitItem> items = p.getContent().stream().map(v -> VisitItem.of((WebVisit)v, (String)((String)titles.get(v.behavior)))).toList();
        return new PageResponse(items, p.getTotalElements(), page, size);
    }

    public PageResponse<VisitItem> listVisits(int page, int size) {
        return this.listVisits(page, size, null, "all", false);
    }

    public VisitStats getVisitStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime dayFrom = today.atStartOfDay();
        LocalDateTime dayTo = today.plusDays(1L).atStartOfDay();
        long visitsToday = this.visits.countFiltered(null, dayFrom, dayTo, false);
        long uniqueIps = this.visits.countDistinctIpsNonAdmin(dayFrom, dayTo);
        LocalDateTime weekFrom = today.minusDays(6L).atStartOfDay();
        List<Object[]> rows = this.visits.topPaths(weekFrom, dayTo, (Pageable)PageRequest.of((int)0, (int)5));
        List<String> paths = rows.stream().map(r -> (String)r[0]).toList();
        Map titles = this.resolveTitles(paths);
        List<TopPage> top = rows.stream().map(r -> new TopPage((String)r[0], (String)titles.get((String)r[0]), ((Number)r[1]).longValue())).toList();
        return new VisitStats(visitsToday, uniqueIps, top);
    }

    private static LocalDateTime[] rangeWindow(String range) {
        LocalDate today = LocalDate.now();
        if ("today".equals(range)) {
            return new LocalDateTime[]{today.atStartOfDay(), today.plusDays(1L).atStartOfDay()};
        }
        if ("7d".equals(range)) {
            return new LocalDateTime[]{today.minusDays(6L).atStartOfDay(), today.plusDays(1L).atStartOfDay()};
        }
        return new LocalDateTime[]{null, null};
    }

    private Map<String, String> resolveTitles(List<String> behaviors) {
        HashSet<Integer> oids = new HashSet<Integer>();
        HashMap<Integer, String> pathByOid = new HashMap<Integer, String>();
        for (String b : behaviors) {
            Matcher m;
            if (b == null || !(m = Pattern.compile("^/info/(\\d+)$").matcher(b.trim())).matches()) continue;
            try {
                int oid = Integer.parseInt(m.group(1));
                oids.add(oid);
                pathByOid.put(oid, b);
            }
            catch (NumberFormatException oid) {}
        }
        HashMap<String, String> out = new HashMap<String, String>();
        if (!oids.isEmpty()) {
            for (Blog blog : this.blogs.findAllById(oids)) {
                String path = (String)pathByOid.get(blog.oid);
                if (path == null || blog.title == null) continue;
                out.put(path, blog.title);
            }
        }
        return out;
    }

    private static int clamp(int size) {
        return Math.min(Math.max(size, 1), 100);
    }
}

