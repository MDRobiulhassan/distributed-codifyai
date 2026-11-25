package com.codifyai.distributed.intelligence_service.repository;

import com.codifyai.distributed.intelligence_service.entity.ChatSession;
import com.codifyai.distributed.intelligence_service.entity.ChatSessionId;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatSessionRepository extends JpaRepository<@NonNull ChatSession,@NonNull ChatSessionId> {
}
