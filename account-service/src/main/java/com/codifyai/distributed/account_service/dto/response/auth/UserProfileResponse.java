package com.codifyai.distributed.account_service.dto.response.auth;

public record UserProfileResponse(
        Long id,
        String username,
        String name
) {
}
