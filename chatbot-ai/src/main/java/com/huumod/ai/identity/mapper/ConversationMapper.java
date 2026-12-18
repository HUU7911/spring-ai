package com.huumod.ai.identity.mapper;

import com.huumod.ai.identity.dto.response.ConversationResponse;
import com.huumod.ai.identity.entity.Conversation;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ConversationMapper {

    ConversationResponse toConversationResponse(Conversation conversation);

    List<ConversationResponse> toConversationResponseList(List<Conversation> conversations);
}