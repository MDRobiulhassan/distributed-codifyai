package com.codifyai.distributed.intelligence_service.repository;

import com.codifyai.distributed.intelligence_service.entity.ChatEvent;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatEventRepository extends JpaRepository<@NonNull ChatEvent,@NonNull Long> {
    Optional<ChatEvent> findBySagaId(String sagaId);
}
