package com.codifyai.distributed.workspace_service.dto.project;

public record FileContentResponse (
        String path,
        String content
){
}
