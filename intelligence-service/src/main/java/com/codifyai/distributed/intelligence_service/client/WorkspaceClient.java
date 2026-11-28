package com.codifyai.distributed.intelligence_service.client;

import com.codifyai.distributed.common_lib.dto.FileTreeDto;
import com.codifyai.distributed.common_lib.enums.ProjectPermission;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "workspace-service", path = "/workspace")
public interface WorkspaceClient {

    @GetMapping("/internal/v1/projects/{projectId}/files/tree")
    FileTreeDto getFileTree(@PathVariable Long projectId, @RequestHeader("Authorization") String authorization);

    @GetMapping("/internal/v1/projects/{projectId}/files/content")
    String getFileContent(@PathVariable("projectId") Long projectId, @RequestParam("path") String path);

    @GetMapping("/internal/v1/projects/{projectId}/permissions/check")
    boolean checkPermission(@PathVariable("projectId") Long projectId, @RequestParam("permission") ProjectPermission permission);

    // New endpoint for saving file content
//    @PutMapping(value = "/internal/v1/projects/{projectId}/files/content", consumes = MediaType.TEXT_PLAIN_VALUE)
//    void saveFile(@PathVariable("projectId") Long projectId, @RequestParam("path") String path, @RequestBody String content);
}
