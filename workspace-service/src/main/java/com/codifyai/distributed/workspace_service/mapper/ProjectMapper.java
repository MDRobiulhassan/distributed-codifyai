package com.codifyai.distributed.workspace_service.mapper;

import com.codifyai.distributed.common_lib.enums.ProjectRole;
import com.codifyai.distributed.workspace_service.dto.response.project.ProjectResponse;
import com.codifyai.distributed.workspace_service.dto.response.project.ProjectSummaryResponse;
import com.codifyai.distributed.workspace_service.entity.Project;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {
    ProjectResponse toProjectResponse(Project project);
    List<ProjectSummaryResponse> toProjectSummaryResponse(List<Project> projects);
    ProjectSummaryResponse toProjectSummaryResponse(Project project, ProjectRole role);
}
