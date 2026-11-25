package com.codifyai.distributed.intelligence_service.service;



import com.codifyai.distributed.intelligence_service.dto.chat.ChatEventResponse;

import java.util.List;

public interface ChatService {
    List<ChatEventResponse.ChatResponse> getProjectChatHistory(Long projectId);
}
