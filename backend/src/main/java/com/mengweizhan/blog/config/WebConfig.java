/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.config.AdminAuditInterceptor
 *  com.mengweizhan.blog.config.AdminAuthInterceptor
 *  com.mengweizhan.blog.config.WebConfig
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.web.servlet.HandlerInterceptor
 *  org.springframework.web.servlet.config.annotation.CorsRegistry
 *  org.springframework.web.servlet.config.annotation.InterceptorRegistry
 *  org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
 *  org.springframework.web.servlet.config.annotation.WebMvcConfigurer
 */
package com.mengweizhan.blog.config;

import com.mengweizhan.blog.config.AdminAuditInterceptor;
import com.mengweizhan.blog.config.AdminAuthInterceptor;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig
implements WebMvcConfigurer {
    private final AdminAuthInterceptor adminAuthInterceptor;
    private final AdminAuditInterceptor adminAuditInterceptor;
    private final String uploadDir;
    private final String corsOrigins;

    public WebConfig(AdminAuthInterceptor adminAuthInterceptor, AdminAuditInterceptor adminAuditInterceptor, @Value(value="${app.upload-dir:./uploads}") String uploadDir, @Value(value="${CORS_ORIGINS:*}") String corsOrigins) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.adminAuditInterceptor = adminAuditInterceptor;
        this.uploadDir = uploadDir;
        this.corsOrigins = corsOrigins;
    }

    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor((HandlerInterceptor)this.adminAuthInterceptor).addPathPatterns(new String[]{"/api/admin/**"}).order(1);
        registry.addInterceptor((HandlerInterceptor)this.adminAuditInterceptor).addPathPatterns(new String[]{"/api/admin/**"}).order(2);
    }

    public void addCorsMappings(CorsRegistry registry) {
        String[] stringArray;
        if ("*".equals(this.corsOrigins)) {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "*";
        } else {
            stringArray = this.corsOrigins.split(",");
        }
        String[] origins = stringArray;
        registry.addMapping("/api/**").allowedOriginPatterns(origins).allowedMethods(new String[]{"GET", "POST", "PUT", "DELETE", "OPTIONS"}).allowedHeaders(new String[]{"*"}).allowCredentials(false).maxAge(3600L);
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path dir = Paths.get(this.uploadDir, new String[0]).toAbsolutePath().normalize();
        registry.addResourceHandler(new String[]{"/uploads/**"})
                .addResourceLocations(new String[]{"file:" + String.valueOf(dir) + "/"})
                .setCacheControl(org.springframework.http.CacheControl.maxAge(365L, java.util.concurrent.TimeUnit.DAYS).cachePublic().immutable());
    }
}

