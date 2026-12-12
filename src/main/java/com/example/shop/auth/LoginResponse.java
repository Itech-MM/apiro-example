package com.example.shop.auth;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String username
) {
}
