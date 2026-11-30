package com.bibliotech.security;

import javax.security.auth.callback.Callback;

public final class TokenCallback implements Callback {
    private String token;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}

