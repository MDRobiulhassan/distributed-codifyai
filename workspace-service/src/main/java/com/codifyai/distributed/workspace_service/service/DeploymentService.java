package com.codifyai.distributed.workspace_service.service;


import com.codifyai.distributed.workspace_service.dto.deploy.DeployResponse;

public interface DeploymentService {
    DeployResponse deploy(Long projectId);
}
