package com.codifyai.distributed.workspace_service.dto.response.project;


import com.codifyai.distributed.common_lib.enums.ProjectRole;

import java.time.Instant;

public record ProjectSummaryResponse(
        Long id,
        String name,
        Instant createdAt,
        Instant updatedAt,
        ProjectRole role
) {
}
