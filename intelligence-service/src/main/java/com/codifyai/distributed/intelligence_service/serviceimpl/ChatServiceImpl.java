package com.codifyai.distributed.intelligence_service.serviceimpl;

import com.codifyai.distributed.common_lib.security.AuthUtil;
import com.codifyai.distributed.intelligence_service.dto.chat.ChatEventResponse;
import com.codifyai.distributed.intelligence_service.entity.ChatMessage;
import com.codifyai.distributed.intelligence_service.entity.ChatSession;
import com.codifyai.distributed.intelligence_service.entity.ChatSessionId;
import com.codifyai.distributed.intelligence_service.mapper.ChatMapper;
import com.codifyai.distributed.intelligence_service.repository.ChatMessageRepository;
import com.codifyai.distributed.intelligence_service.repository.ChatSessionRepository;
import com.codifyai.distributed.intelligence_service.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final AuthUtil authUtil;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMapper chatMapper;

    @Override
    public List<ChatEventResponse.ChatResponse> getProjectChatHistory(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        ChatSession chatSession = chatSessionRepository.getReferenceById(
                new ChatSessionId(projectId, userId)
        );
        List<ChatMessage> chatMessageList = chatMessageRepository.findByChatSession(chatSession);
        return chatMapper.fromListOfChatMessage(chatMessageList);
    }
}
