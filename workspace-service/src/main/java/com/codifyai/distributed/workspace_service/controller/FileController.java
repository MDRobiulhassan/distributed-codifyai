package com.codifyai.distributed.workspace_service.controller;

import com.codifyai.distributed.workspace_service.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/projects/{projectId}/files")
public class FileController {

    private final ProjectFileService projectFileService;

    @GetMapping
    public ResponseEntity<?> getFileTree(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectFileService.getFileTree(projectId));
    }

    @GetMapping("/content")
    public ResponseEntity<?> getFile(@PathVariable Long projectId, @RequestParam String path) {
        return ResponseEntity.ok(projectFileService.getFileContent(projectId, path));
    }

    // New endpoint for saving file content
    @PutMapping(value = "/content", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<?> saveFile(@PathVariable Long projectId, @RequestParam String path, @RequestBody String content) {
        projectFileService.saveFile(projectId, path, content);
        return ResponseEntity.noContent().build();
    }

}
