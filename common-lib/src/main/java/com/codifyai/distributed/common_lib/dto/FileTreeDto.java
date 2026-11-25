package com.codifyai.distributed.common_lib.dto;

import java.util.List;

public record FileTreeDto(
        List<FileNode> files
) {
}
