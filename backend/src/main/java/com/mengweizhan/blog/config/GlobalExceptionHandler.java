/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.config.GlobalExceptionHandler
 *  com.mengweizhan.blog.service.AuthService$AuthException
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.ExceptionHandler
 *  org.springframework.web.bind.annotation.RestControllerAdvice
 *  org.springframework.web.multipart.MaxUploadSizeExceededException
 *  org.springframework.web.server.ResponseStatusException
 */
package com.mengweizhan.blog.config;

import com.mengweizhan.blog.service.AuthService;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(value={AuthService.AuthException.class})
    public ResponseEntity<Map<String, Object>> auth(AuthService.AuthException e) {
        return ResponseEntity.status((int)e.httpStatus).body(Map.of("code", e.code, "message", e.getMessage()));
    }

    @ExceptionHandler(value={ResponseStatusException.class})
    public ResponseEntity<Map<String, Object>> responseStatus(ResponseStatusException e) {
        HttpStatus status = HttpStatus.resolve((int)e.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.BAD_REQUEST;
        }
        return ResponseEntity.status((HttpStatusCode)status).body(Map.of("code", status.name(), "message", e.getReason() == null ? status.getReasonPhrase() : e.getReason()));
    }

    @ExceptionHandler(value={MaxUploadSizeExceededException.class})
    public ResponseEntity<Map<String, Object>> maxUpload(MaxUploadSizeExceededException e) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.PAYLOAD_TOO_LARGE).body(Map.of("code", "FILE_TOO_LARGE", "message", "\u6587\u4ef6\u8d85\u8fc7 10MB \u9650\u5236"));
    }

    @ExceptionHandler(value={Exception.class})
    public ResponseEntity<Map<String, Object>> generic(Exception e) {
        log.error("\u672a\u5904\u7406\u5f02\u5e38", (Throwable)e);
        return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("code", "INTERNAL_ERROR", "message", "\u670d\u52a1\u5668\u5185\u90e8\u9519\u8bef"));
    }
}

