package com.codifyai.distributed.workspace_service.serviceimpl;

import com.codifyai.distributed.common_lib.dto.PlanDto;
import com.codifyai.distributed.common_lib.enums.ProjectPermission;
import com.codifyai.distributed.common_lib.enums.ProjectRole;
import com.codifyai.distributed.common_lib.error.BadRequestException;
import com.codifyai.distributed.common_lib.error.ResourceNotFoundException;
import com.codifyai.distributed.common_lib.security.AuthUtil;
import com.codifyai.distributed.workspace_service.client.AccountClient;
import com.codifyai.distributed.workspace_service.dto.request.project.ProjectRequest;
import com.codifyai.distributed.workspace_service.dto.response.project.ProjectResponse;
import com.codifyai.distributed.workspace_service.dto.response.project.ProjectSummaryResponse;
import com.codifyai.distributed.workspace_service.entity.Project;
import com.codifyai.distributed.workspace_service.entity.ProjectMember;
import com.codifyai.distributed.workspace_service.entity.ProjectMemberId;
import com.codifyai.distributed.workspace_service.mapper.ProjectMapper;
import com.codifyai.distributed.workspace_service.repository.ProjectMemberRepository;
import com.codifyai.distributed.workspace_service.repository.ProjectRepository;
import com.codifyai.distributed.workspace_service.security.SecurityExpressions;
import com.codifyai.distributed.workspace_service.service.ProjectService;
import com.codifyai.distributed.workspace_service.service.ProjectTemplateService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class ProjectServiceImpl implements ProjectService {

    ProjectRepository projectRepository;
    ProjectMapper projectMapper;
    ProjectMemberRepository projectMemberRepository;
    AuthUtil authUtil;
    ProjectTemplateService projectTemplateService;
    AccountClient accountClient;
    SecurityExpressions securityExpressions;


    @Override
    public List<ProjectSummaryResponse> getUserProjects() {
        Long userId = authUtil.getCurrentUserId();
        var projectsWithRoles = projectRepository.findAllAccessibleByUser(userId);
        return projectsWithRoles.stream()
                .map(projectWithRole -> projectMapper.toProjectSummaryResponse(
                        projectWithRole.getProject(),
                        projectWithRole.getProjectRole()
                ))
                .toList();
    }

    @Override
    @PreAuthorize("@security.canViewProject(#projectId)")
    public ProjectSummaryResponse getUserProjectById(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        var projectWithRole = projectRepository.findAccessibleProjectByIdWithRole(userId, projectId)
                .orElseThrow(() -> new BadRequestException("Project Not Found"));
        return projectMapper.toProjectSummaryResponse(projectWithRole.getProject(), projectWithRole.getProjectRole());
    }

    @Override
    public ProjectResponse createProject(ProjectRequest request) {

        if (!canCreateProject()) {
            throw new BadRequestException("You have reached the maximum number of projects allowed for your subscription plan. Please upgrade your plan to create more projects.");
        }

        Long ownerUserId = authUtil.getCurrentUserId();


        Project project = Project.builder()
                .name(request.name())
                .isPublic(false)
                .build();
        project = projectRepository.save(project);

        ProjectMemberId projectMemberId = new ProjectMemberId(project.getId(), ownerUserId);
        ProjectMember projectMember = ProjectMember.builder()
                .id(projectMemberId)
                .projectRole(ProjectRole.OWNER)
                .acceptedAt(Instant.now())
                .invitedAt(Instant.now())
                .project(project)
                .build();

        projectMemberRepository.save(projectMember);
        projectTemplateService.initializeProjectFromTemplate(project.getId());
        return projectMapper.toProjectResponse(project);
    }

    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public ProjectResponse updateProject(ProjectRequest request, Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        Project project = getAllAccessibleProjectByUser(userId, projectId);

        project.setName(request.name());
        project = projectRepository.save(project);
        return projectMapper.toProjectResponse(project);
    }

    @Override
    @PreAuthorize("@security.canDeleteProject(#projectId)")
    public void softDelete(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        Project project = getAllAccessibleProjectByUser(userId, projectId);

        project.setDeletedAt(Instant.now());
        projectRepository.save(project);
    }

    @Override
    public boolean hasPermission(Long projectId, ProjectPermission permission) {
        return securityExpressions.hasPermission(projectId, permission);
    }

    public Project getAllAccessibleProjectByUser(Long userId, Long projectId) {
        return projectRepository.findAccessibleProjectById(userId, projectId).orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));
    }

    private boolean canCreateProject() {
        Long userId = authUtil.getCurrentUserId();
        if(userId == null){
            return false;
        }

        PlanDto plan = accountClient.getCurrentSubscriptionPlanByUser();

        int maxAllowed = plan.maxProjects();
        int ownedCount = projectMemberRepository.countProjectOwnedByUser(userId);

        return ownedCount < maxAllowed;
    }
}
