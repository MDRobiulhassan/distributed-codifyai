package com.codifyai.distributed.workspace_service.service;


import com.codifyai.distributed.workspace_service.dto.response.deploy.DeployResponse;

public interface DeploymentService {
    DeployResponse deploy(Long projectId);
}
