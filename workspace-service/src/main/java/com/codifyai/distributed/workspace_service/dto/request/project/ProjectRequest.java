package com.codifyai.distributed.workspace_service.dto.request.project;

import jakarta.validation.constraints.NotBlank;

public record ProjectRequest(
        @NotBlank String name
) {
}
