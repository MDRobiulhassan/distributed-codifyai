package com.codifyai.distributed.workspace_service.repository;

import com.codifyai.distributed.workspace_service.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent,Long> {
    boolean existsBySagaId(String sagaId);
}
