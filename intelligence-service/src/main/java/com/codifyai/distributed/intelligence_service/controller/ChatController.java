package com.codifyai.distributed.intelligence_service.controller;

import com.codifyai.distributed.intelligence_service.dto.chat.ChatRequest;
import com.codifyai.distributed.intelligence_service.dto.chat.StreamResponse;
import com.codifyai.distributed.intelligence_service.service.AiGenerationService;
import com.codifyai.distributed.intelligence_service.service.ChatService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequestMapping("/chat")
public class ChatController {

    AiGenerationService aiGenerationService;
    ChatService chatService;

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<?> streamChat(@RequestBody ChatRequest request,@RequestHeader("Authorization") String authorization) {
        return aiGenerationService.streamResponse(request.message(), request.projectId(),authorization)
                .map(data -> ServerSentEvent.<StreamResponse>builder()
                        .data(data)
                        .build());
    }

    @GetMapping(value = "/projects/{projectId}")
    public ResponseEntity<?> getChatHistory(@PathVariable Long projectId) {
        return ResponseEntity.ok(chatService.getProjectChatHistory(projectId));
    }
}
