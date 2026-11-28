package com.codifyai.distributed.intelligence_service.serviceimpl;

import com.codifyai.distributed.common_lib.enums.ChatEventStatus;
import com.codifyai.distributed.common_lib.enums.ChatEventType;
import com.codifyai.distributed.common_lib.enums.MessageRole;
import com.codifyai.distributed.common_lib.event.FileStoreRequestEvent;
import com.codifyai.distributed.common_lib.security.AuthUtil;
import com.codifyai.distributed.intelligence_service.client.WorkspaceClient;
import com.codifyai.distributed.intelligence_service.dto.chat.StreamResponse;
import com.codifyai.distributed.intelligence_service.entity.ChatEvent;
import com.codifyai.distributed.intelligence_service.entity.ChatMessage;
import com.codifyai.distributed.intelligence_service.entity.ChatSession;
import com.codifyai.distributed.intelligence_service.entity.ChatSessionId;
import com.codifyai.distributed.intelligence_service.llm.LLMResponseParser;
import com.codifyai.distributed.intelligence_service.llm.PromptUtils;
import com.codifyai.distributed.intelligence_service.llm.advisors.FileTreeContextAdvisors;
import com.codifyai.distributed.intelligence_service.llm.tools.CodeGenerationTools;
import com.codifyai.distributed.intelligence_service.repository.ChatEventRepository;
import com.codifyai.distributed.intelligence_service.repository.ChatMessageRepository;
import com.codifyai.distributed.intelligence_service.repository.ChatSessionRepository;
import com.codifyai.distributed.intelligence_service.service.AiGenerationService;
import com.codifyai.distributed.intelligence_service.service.UsageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;


@Service
@Slf4j
@RequiredArgsConstructor
public class AiGenerationServiceImpl implements AiGenerationService {

    private static final Pattern FILE_TAG_PATTERN = Pattern.compile("<file path=\"([^\"]+)\">([\\s\\S]*?)</file>", Pattern.DOTALL);
    private final ChatClient chatClient;
    private final AuthUtil authUtil;
    private final FileTreeContextAdvisors fileTreeContextAdvisors;
    private final LLMResponseParser llmResponseParser;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatEventRepository chatEventRepository;
    private final UsageService usageService;
    private final WorkspaceClient workspaceClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public Flux<StreamResponse> streamResponse(String userMessage, Long projectId, String authorization) {
//        usageService.checkDailyTokensUsage();

        Long userId = authUtil.getCurrentUserId();
        ChatSession chatSession = createChatSessionIfNotExists(projectId, userId);

        Map<String, Object> advisorParams = Map.of(
                "userId", userId,
                "projectId", projectId,
                "authorization", authorization
        );

        StringBuilder fullResponseBuffer = new StringBuilder();

        CodeGenerationTools codeGenerationTools = new CodeGenerationTools(projectId, workspaceClient);

        AtomicReference<Long> startTime = new AtomicReference<>(System.currentTimeMillis());
        AtomicReference<Long> endTime = new AtomicReference<>(0L);
        AtomicReference<Usage> usageRef = new AtomicReference<>();

        return chatClient.prompt()
                .system(PromptUtils.CODE_GENERATION_SYSTEM_PROMPT)
                .user(userMessage)
                .tools(codeGenerationTools)
                .advisors(
                        advisorSpec -> advisorSpec
                                .params(advisorParams)
                                .advisors(fileTreeContextAdvisors)
                )
                .stream()
                .chatResponse()
                .doOnNext(response -> {
                    String content = Objects.requireNonNull(response.getResult()).getOutput().getText();

                    if (content != null && !content.isEmpty() && endTime.get() == 0) {
                        endTime.set(System.currentTimeMillis());
                    }

                    if (response.getMetadata().getUsage() != null) {
                        usageRef.set(response.getMetadata().getUsage());
                    }

                    fullResponseBuffer.append(content);
                })
                .doFinally(signalType -> Schedulers.boundedElastic()
                        .schedule(() ->
                                {
                                    long duration = (endTime.get() - startTime.get()) / 1000;
                                    finaliseChats(userMessage, chatSession, fullResponseBuffer.toString(), duration, usageRef.get(), userId);
                                }
                        ))
                .doOnError(error ->
                        log.error("Error while streaming chat response: {}", error.getMessage(), error)
                )
                .map(response -> {
                    String text = Objects.requireNonNull(response.getResult()).getOutput().getText();
                    return new StreamResponse(text != null ? text : "");
                })
                .onErrorResume(error -> Flux.just(
                        new StreamResponse(
                                "\n\n[Generation interrupted: " + error.getMessage() + "]"
                        )
                ));
    }

    private void finaliseChats(String userMessage, ChatSession chatSession, String fullText, Long duration, Usage usage, Long userId) {
        Long projectId = chatSession.getId().getProjectId();

        if (usage != null) {
            int totalTokensUsed = usage.getTotalTokens();
            usageService.recordTokenUsage(chatSession.getId().getUserId(), totalTokensUsed);
        }

        chatMessageRepository.save(
                ChatMessage.builder()
                        .chatSession(chatSession)
                        .role(MessageRole.USER)
                        .content(userMessage)
                        .tokenUsed(usage.getPromptTokens())
                        .build()
        );

        ChatMessage assistantChatMessage = ChatMessage.builder()
                .chatSession(chatSession)
                .role(MessageRole.ASSISTANT)
                .content("Assistant message here.....")
                .tokenUsed(usage.getCompletionTokens())
                .build();

        assistantChatMessage = chatMessageRepository.save(assistantChatMessage);

        List<ChatEvent> chatEventList = llmResponseParser.parseChatEvents(fullText, assistantChatMessage);
        chatEventList.add(0, ChatEvent.builder()
                .type(ChatEventType.THOUGHT)
                .status(ChatEventStatus.CONFIRMED)
                .chatMessage(assistantChatMessage)
                .content("Thought for " + duration + "s")
                .sequenceOrder(0)
                .build());

        chatEventList.stream()
                .filter(e -> e.getType() == ChatEventType.FILE_EDIT)
                .forEach(e -> {
                    String sagaId = UUID.randomUUID().toString();
                    e.setSagaId(sagaId);
                    FileStoreRequestEvent fileStoreRequestEvent = new FileStoreRequestEvent(
                            projectId,
                            sagaId,
                            e.getFilePath(),
                            e.getContent(),
                            userId
                    );
                    kafkaTemplate.send("file-storage-request-event", "project-" + projectId, fileStoreRequestEvent);
                });
        chatEventRepository.saveAll(chatEventList);
    }

    private ChatSession createChatSessionIfNotExists(Long projectId, Long userId) {
        ChatSessionId chatSessionId = new ChatSessionId(projectId, userId);
        ChatSession chatSession = chatSessionRepository.findById(chatSessionId).orElse(null);

        if (chatSession == null) {
            chatSession = ChatSession.builder()
                    .id(chatSessionId)
                    .build();

            chatSession = chatSessionRepository.save(chatSession);
        }

        return chatSession;
    }
}
