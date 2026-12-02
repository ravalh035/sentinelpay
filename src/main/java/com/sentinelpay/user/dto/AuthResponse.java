package com.sentinelpay.user.dto;

public record AuthResponse(String token, String tokenType, long expiresInSeconds, String role) {
    public static AuthResponse bearer(String token, long expiresInSeconds, String role) {
        return new AuthResponse(token, "Bearer", expiresInSeconds, role);
    }
}
