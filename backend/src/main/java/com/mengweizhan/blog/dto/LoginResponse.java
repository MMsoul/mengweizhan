/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.dto.LoginResponse
 *  com.mengweizhan.blog.dto.LoginResponse$UserInfo
 */
package com.mengweizhan.blog.dto;

import com.mengweizhan.blog.dto.LoginResponse;

public record LoginResponse(String token, String tokenType, long expiresIn, UserInfo user) {
    public record UserInfo(String uid, String username, String nickName) {
    }





}

