/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.controller.HealthController
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.ObjectProvider
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mengweizhan.blog.controller;

import java.sql.Connection;
import java.time.Instant;
import java.util.Map;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/health"})
public class HealthController {
    private static final Logger log = LoggerFactory.getLogger(HealthController.class);
    private final ObjectProvider<DataSource> dataSource;

    public HealthController(ObjectProvider<DataSource> dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    public Map<String, Object> health() {
        String db = "down";
        DataSource ds = (DataSource)this.dataSource.getIfAvailable();
        if (ds != null) {
            try (Connection c = ds.getConnection();){
                if (c.isValid(2)) {
                    db = "up";
                }
            }
            catch (Exception e) {
                log.warn("\u5065\u5eb7\u68c0\u67e5\u8fde\u6570\u636e\u5e93\u5931\u8d25\uff1a{}", e.getMessage());
            }
        }
        return Map.of("status", "up".equals(db) ? "ok" : "degraded", "service", "mengweizhan-blog", "db", db, "time", Instant.now().toString());
    }
}

