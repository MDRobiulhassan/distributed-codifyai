package com.codifyai.distributed.workspace_service.repository;

import com.codifyai.distributed.workspace_service.entity.ProjectFile;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectFileRepository extends JpaRepository<@NonNull ProjectFile,@NonNull Long> {
    Optional<ProjectFile> findByProjectIdAndPath(Long projectId, String cleanPath);

    List<ProjectFile> findByProjectId(Long projectId);
}
