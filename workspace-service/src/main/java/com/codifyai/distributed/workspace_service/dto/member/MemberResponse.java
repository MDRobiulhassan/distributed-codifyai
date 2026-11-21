package com.codifyai.distributed.workspace_service.dto.member;


import com.codifyai.distributed.common_lib.enums.ProjectRole;

import java.time.Instant;

public record MemberResponse(
        Long id,
        String username,
        String name,
        String avatarUrl,
        ProjectRole projectRole,
        Instant invitedAt
) {
}
