package com.codifyai.distributed.workspace_service.dto.project;

import org.jetbrains.annotations.NotNull;

public record FileNode(
        String path
) {
    @NotNull
    @Override
    public String toString() {
        return path;
    }
}
