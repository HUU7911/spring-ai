package com.huumod.ai.identity.mapper;

import com.huumod.ai.identity.dto.response.ChatMessageResponse;
import com.huumod.ai.identity.entity.ChatMessage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {

    ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage);

    List<ChatMessageResponse> toChatMessageResponses(List<ChatMessage> chatMessages);
}