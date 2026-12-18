package com.huumod.ai.chat.mapper;

import com.huumod.ai.chat.dto.response.ConversationResponse;
import com.huumod.ai.chat.entity.Conversation;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ConversationMapper {

    ConversationResponse toConversationResponse(Conversation conversation);

    List<ConversationResponse> toConversationResponseList(List<Conversation> conversations);
}