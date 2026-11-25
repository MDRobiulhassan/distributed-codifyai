package com.codifyai.distributed.intelligence_service.mapper;


import com.codifyai.distributed.intelligence_service.dto.chat.ChatEventResponse;
import com.codifyai.distributed.intelligence_service.entity.ChatMessage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatMapper {
    List<ChatEventResponse.ChatResponse> fromListOfChatMessage(List<ChatMessage> chatMessages);
}
