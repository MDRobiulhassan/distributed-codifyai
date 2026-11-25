package com.codifyai.distributed.intelligence_service.repository;

import com.codifyai.distributed.intelligence_service.entity.ChatEvent;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatEventRepository extends JpaRepository<@NonNull ChatEvent,@NonNull Long> {
}
