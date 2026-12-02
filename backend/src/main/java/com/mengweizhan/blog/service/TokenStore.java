/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mengweizhan.blog.service.TokenService$TokenInfo
 *  com.mengweizhan.blog.service.TokenStore
 */
package com.mengweizhan.blog.service;

import com.mengweizhan.blog.service.TokenService;
import java.time.Duration;

public interface TokenStore {
    public void store(String var1, TokenService.TokenInfo var2, Duration var3);

    public TokenService.TokenInfo load(String var1);

    public void delete(String var1);

    public void revokeAllForUser(String var1);
}

