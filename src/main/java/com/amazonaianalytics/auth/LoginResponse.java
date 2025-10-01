package com.amazonaianalytics.auth;

public record LoginResponse(
    String email,
    String token,
    String refreshToken,
    String userId) {
}
