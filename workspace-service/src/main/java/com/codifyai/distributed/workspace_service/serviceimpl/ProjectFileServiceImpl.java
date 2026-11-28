package com.codifyai.distributed.workspace_service.serviceimpl;

import com.codifyai.distributed.common_lib.dto.FileNode;
import com.codifyai.distributed.common_lib.dto.FileTreeDto;
import com.codifyai.distributed.common_lib.error.ResourceNotFoundException;
import com.codifyai.distributed.workspace_service.dto.project.FileContentResponse;
import com.codifyai.distributed.workspace_service.entity.Project;
import com.codifyai.distributed.workspace_service.entity.ProjectFile;
import com.codifyai.distributed.workspace_service.mapper.ProjectFileMapper;
import com.codifyai.distributed.workspace_service.repository.ProjectFileRepository;
import com.codifyai.distributed.workspace_service.repository.ProjectRepository;
import com.codifyai.distributed.workspace_service.service.ProjectFileService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectFileServiceImpl implements ProjectFileService {

    private final MinioClient minioClient;
    private final ProjectRepository projectRepository;
    private final ProjectFileRepository projectFileRepository;
    private final ProjectFileMapper projectFileMapper;

    @Value("${minio.project-bucket}")
    private String projectBucket;

    private static final String BUCKET_NAME = "codify-ai";

    @Override
    public FileTreeDto getFileTree(Long projectId) {
        List<ProjectFile> projectFiles = projectFileRepository.findByProjectId(projectId);
        List<FileNode> projectFileNodes = projectFileMapper.toListOfFileNode(projectFiles);
        return new FileTreeDto(projectFileNodes);
    }

    @Override
    public String getFileContent(Long projectId, String path) {
        String objectName = projectId + "/" + path;
        try (
                InputStream is = minioClient.getObject(
                        GetObjectArgs.builder()
                                .bucket(BUCKET_NAME)
                                .object(objectName)
                                .build())) {

            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Failed to read file: {}/{}", projectId, path, e);
            throw new RuntimeException("Failed to read file content", e);
        }
    }

    @Transactional
    @Override
    public void saveFile(Long projectId, String filePath, String fileContent) {
        Project project = projectRepository.findById(projectId).orElseThrow(
                () -> new ResourceNotFoundException("Project", projectId.toString())
        );

        String cleanPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;
        String objectKey = project.getId() + "/" + cleanPath;

        try {
            byte[] contentBytes = fileContent.getBytes(StandardCharsets.UTF_8);
            InputStream inputStream = new ByteArrayInputStream(contentBytes);
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(projectBucket)
                            .object(objectKey)
                            .stream(inputStream, (long) contentBytes.length, -1L)
                            .contentType(determineContentType(filePath))
                            .build()
            );

            ProjectFile projectFile = projectFileRepository.findByProjectIdAndPath(projectId, cleanPath)
                    .orElseGet(() -> ProjectFile.builder()
                            .project(project)
                            .path(cleanPath)
                            .minioObjectKey(objectKey)
                            .createdAt(Instant.now())
                            .build()
                    );

            projectFile.setUpdatedAt(Instant.now());
            projectFileRepository.save(projectFile);

            log.info("Saved File : {}", objectKey);
        } catch (Exception e) {
            log.error("Error Saving File : {}/{}", projectId, cleanPath, e);
            throw new RuntimeException("File Saved Failed", e);
        }
    }

    private String determineContentType(String filePath) {
        String type = URLConnection.guessContentTypeFromName(filePath);
        if (type != null) return type;
        if (filePath.endsWith(".jsx") || filePath.endsWith(".ts") || filePath.endsWith(".tsx"))
            return "text/javascript";
        if (filePath.endsWith(".json")) return "application/json";
        if (filePath.endsWith(".css")) return "text/css";
        return "text/plain";
    }
}
