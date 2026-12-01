package com.codifyai.distributed.account_service.dto.response.auth;

public record AuthResponse(
        String token,
        UserProfileResponse user
) {
}
