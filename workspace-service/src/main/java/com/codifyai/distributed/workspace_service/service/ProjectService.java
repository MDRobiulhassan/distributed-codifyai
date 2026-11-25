package com.codifyai.distributed.workspace_service.service;


import com.codifyai.distributed.common_lib.enums.ProjectPermission;
import com.codifyai.distributed.workspace_service.dto.project.ProjectRequest;
import com.codifyai.distributed.workspace_service.dto.project.ProjectResponse;
import com.codifyai.distributed.workspace_service.dto.project.ProjectSummaryResponse;

import java.util.List;

public interface ProjectService {
    List<ProjectSummaryResponse> getUserProjects();

    ProjectSummaryResponse getUserProjectById(Long id);

    ProjectResponse createProject(ProjectRequest request);

    ProjectResponse updateProject(ProjectRequest request, Long id);

    void softDelete(Long id);

    boolean hasPermission(Long projectId, ProjectPermission permission);
}
