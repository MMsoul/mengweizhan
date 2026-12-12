package com.mengweizhan.blog.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 零外部依赖的阿里云 OSS 上传服务（基于 Java 17 HttpClient + OSS V1 HMAC-SHA1 签名）。
 * 未配置 OSS 环境变量时自动保持关闭状态，上传逻辑回退到本地磁盘目录。
 */
@Service
public class OssStorageService {
    private static final Logger log = LoggerFactory.getLogger(OssStorageService.class);
    private static final DateTimeFormatter RFC1123 =
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US).withZone(ZoneOffset.UTC);
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "gif", "image/gif",
            "webp", "image/webp",
            "svg", "image/svg+xml"
    );

    private final String endpoint;
    private final String bucket;
    private final String accessKeyId;
    private final String accessKeySecret;
    private final String publicBaseUrl;
    private final HttpClient httpClient;

    public OssStorageService(
            @Value("${app.oss.endpoint:}") String endpoint,
            @Value("${app.oss.bucket:}") String bucket,
            @Value("${app.oss.access-key-id:}") String accessKeyId,
            @Value("${app.oss.access-key-secret:}") String accessKeySecret,
            @Value("${app.oss.public-base-url:}") String publicBaseUrl) {
        this.endpoint = normalizeHost(endpoint);
        this.bucket = bucket == null ? "" : bucket.trim();
        this.accessKeyId = accessKeyId == null ? "" : accessKeyId.trim();
        this.accessKeySecret = accessKeySecret == null ? "" : accessKeySecret.trim();
        this.publicBaseUrl = stripTrailingSlash(publicBaseUrl);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        if (isEnabled()) {
            log.info("OSS 对象存储已启用：bucket={}, endpoint={}, publicBaseUrl={}",
                    this.bucket, this.endpoint, resolvedPublicBaseUrl());
        }
    }

    public boolean isEnabled() {
        return !endpoint.isBlank() && !bucket.isBlank() && !accessKeyId.isBlank() && !accessKeySecret.isBlank();
    }

    public String resolvedPublicBaseUrl() {
        if (!publicBaseUrl.isBlank()) {
            return publicBaseUrl;
        }
        return "https://" + bucket + "." + endpoint;
    }

    public String upload(String objectKey, byte[] bytes, String ext) throws IOException {
        if (!isEnabled()) {
            throw new IllegalStateException("OSS 未配置");
        }
        String cleanKey = objectKey.startsWith("/") ? objectKey.substring(1) : objectKey;
        String contentType = CONTENT_TYPES.getOrDefault(ext == null ? "" : ext.toLowerCase(Locale.ROOT), "application/octet-stream");
        String date = RFC1123.format(ZonedDateTime.now(ZoneOffset.UTC));
        String authorization = buildAuthorization("PUT", contentType, date, cleanKey);
        URI uri = URI.create("https://" + bucket + "." + endpoint + "/" + cleanKey);

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(30))
                .header("Date", date)
                .header("Content-Type", contentType)
                .header("Cache-Control", "public, max-age=31536000, immutable")
                .header("Authorization", authorization)
                .PUT(HttpRequest.BodyPublishers.ofByteArray(bytes))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.error("OSS 上传失败 status={} key={} body={}", response.statusCode(), cleanKey, response.body());
                throw new IOException("OSS 上传失败，HTTP " + response.statusCode());
            }
            return resolvedPublicBaseUrl() + "/" + cleanKey;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("OSS 上传被中断", e);
        }
    }

    String buildAuthorization(String method, String contentType, String rfc1123Date, String objectKey) {
        String cleanKey = objectKey.startsWith("/") ? objectKey.substring(1) : objectKey;
        String stringToSign = method + "\n\n" + contentType + "\n" + rfc1123Date + "\n/" + bucket + "/" + cleanKey;
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(accessKeySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            byte[] raw = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
            return "OSS " + accessKeyId + ":" + Base64.getEncoder().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("计算 OSS 签名失败", e);
        }
    }

    private static String normalizeHost(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.startsWith("https://")) s = s.substring(8);
        else if (s.startsWith("http://")) s = s.substring(7);
        return stripTrailingSlash(s);
    }

    private static String stripTrailingSlash(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        while (s.endsWith("/")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }
}
