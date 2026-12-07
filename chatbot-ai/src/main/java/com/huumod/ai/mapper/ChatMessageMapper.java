package com.huumod.ai.mapper;

import com.huumod.ai.dto.response.ChatMessageResponse;
import com.huumod.ai.entity.ChatMessage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {

    ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage);

    List<ChatMessageResponse> toChatMessageResponses(List<ChatMessage> chatMessages);
}