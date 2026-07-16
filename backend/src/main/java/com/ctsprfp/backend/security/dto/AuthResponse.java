package com.ctsprfp.backend.security.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        UserSummary user
) {
}
