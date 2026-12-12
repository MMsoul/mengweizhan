package com.mengweizhan.blog.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OssStorageServiceTest {

    @Test
    void disabledWhenConfigIncomplete() {
        OssStorageService svc = new OssStorageService("", "mengweizhan-blog", "ak", "sk", "");
        assertFalse(svc.isEnabled());
    }

    @Test
    void enabledAndNormalizesUrlsAndSignature() {
        OssStorageService svc = new OssStorageService(
                "https://oss-cn-beijing.aliyuncs.com/",
                "mengweizhan-blog",
                "test-ak",
                "test-sk",
                "https://img.mengweizhan.com/"
        );
        assertTrue(svc.isEnabled());
        assertEquals("https://img.mengweizhan.com", svc.resolvedPublicBaseUrl());
        String auth = svc.buildAuthorization("PUT", "image/webp", "Sat, 12 Dec 2026 08:00:00 GMT", "uploads/2026/12/a.webp");
        assertTrue(auth.startsWith("OSS test-ak:"));
    }
}
