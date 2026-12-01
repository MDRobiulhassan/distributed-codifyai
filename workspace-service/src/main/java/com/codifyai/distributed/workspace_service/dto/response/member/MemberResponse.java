package com.codifyai.distributed.workspace_service.dto.response.member;


import com.codifyai.distributed.common_lib.enums.ProjectRole;

import java.time.Instant;

public record MemberResponse(
        Long userId,
        String username,
        String name,
        ProjectRole projectRole,
        Instant invitedAt
) {
}
