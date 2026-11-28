package com.codifyai.distributed.intelligence_service.consumer;

import com.codifyai.distributed.common_lib.enums.ChatEventStatus;
import com.codifyai.distributed.common_lib.event.FileStoreResponseEvent;
import com.codifyai.distributed.intelligence_service.repository.ChatEventRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class IntelligenceSagaResponseHandler {

    private final ChatEventRepository chatEventRepository;

    @Transactional
    @KafkaListener(topics = "file-store-responses", groupId = "intelligence-group")
    public void handleSagaResponse(FileStoreResponseEvent responseEvent) {
        chatEventRepository.findBySagaId(responseEvent.sagaId()).ifPresent(chatEvent -> {
            if (!ChatEventStatus.PENDING.equals(chatEvent.getStatus())) {
                log.info("Response for sagaId {} has already been processed. Skipping.", responseEvent.sagaId());
                return;
            }

            if (responseEvent.success()) {
                chatEvent.setStatus(ChatEventStatus.CONFIRMED);
                log.info("Saga response for sagaId {} processed successfully.", responseEvent.sagaId());
            } else {
                log.error("Saga response for sagaId {} failed with error: {}", responseEvent.sagaId(), responseEvent.errorMessage());
                chatEvent.setStatus(ChatEventStatus.FAILED);
            }
        });
    }
}
