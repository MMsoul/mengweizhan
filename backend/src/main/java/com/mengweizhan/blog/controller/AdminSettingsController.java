/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.controller.AdminSettingsController
 *  com.mengweizhan.blog.dto.AdminStats
 *  com.mengweizhan.blog.dto.BlogLinkRequest
 *  com.mengweizhan.blog.dto.PageResponse
 *  com.mengweizhan.blog.dto.SettingsRequest
 *  com.mengweizhan.blog.dto.SettingsResponse
 *  com.mengweizhan.blog.dto.VisitItem
 *  com.mengweizhan.blog.dto.VisitStats
 *  com.mengweizhan.blog.entity.BlogLink
 *  com.mengweizhan.blog.entity.SysLog
 *  com.mengweizhan.blog.service.SettingsService
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mengweizhan.blog.controller;

import com.mengweizhan.blog.dto.AdminStats;
import com.mengweizhan.blog.dto.BlogLinkRequest;
import com.mengweizhan.blog.dto.PageResponse;
import com.mengweizhan.blog.dto.SettingsRequest;
import com.mengweizhan.blog.dto.SettingsResponse;
import com.mengweizhan.blog.dto.VisitItem;
import com.mengweizhan.blog.dto.VisitStats;
import com.mengweizhan.blog.entity.BlogLink;
import com.mengweizhan.blog.entity.SysLog;
import com.mengweizhan.blog.service.SettingsService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/admin"})
public class AdminSettingsController {
    private final SettingsService settings;

    public AdminSettingsController(SettingsService settings) {
        this.settings = settings;
    }

    @GetMapping(value={"/settings"})
    public SettingsResponse getSettings() {
        return this.settings.publicSettings();
    }

    @PutMapping(value={"/settings"})
    public SettingsResponse updateSettings(@RequestBody SettingsRequest req) {
        return this.settings.updateSettings(req);
    }

    @GetMapping(value={"/links"})
    public List<BlogLink> listLinks() {
        return this.settings.listLinks();
    }

    @PostMapping(value={"/links"})
    public BlogLink createLink(@RequestBody BlogLinkRequest req) {
        return this.settings.createLink(req);
    }

    @PutMapping(value={"/links/{uid}"})
    public BlogLink updateLink(@PathVariable String uid, @RequestBody BlogLinkRequest req) {
        return this.settings.updateLink(uid, req);
    }

    @DeleteMapping(value={"/links/{uid}"})
    public ResponseEntity<Void> deleteLink(@PathVariable String uid) {
        this.settings.deleteLink(uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value={"/stats"})
    public AdminStats getStats() {
        return this.settings.getStats();
    }

    @GetMapping(value={"/logs"})
    public PageResponse<SysLog> listLogs(@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size) {
        return this.settings.listLogs(page, size);
    }

    @GetMapping(value={"/visits"})
    public PageResponse<VisitItem> listVisits(@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="15") int size, @RequestParam(required=false) String q, @RequestParam(defaultValue="all") String range, @RequestParam(defaultValue="false") boolean includeAdmin) {
        return this.settings.listVisits(page, size, q, range, includeAdmin);
    }

    @GetMapping(value={"/visit-stats"})
    public VisitStats getVisitStats() {
        return this.settings.getVisitStats();
    }
}

