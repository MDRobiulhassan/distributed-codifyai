package com.codifyai.distributed.workspace_service.dto.request.member;

import com.codifyai.distributed.common_lib.enums.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(
        @NotNull ProjectRole role
) {
}
