package com.huumod.ai.identity.dto.response;

import com.huumod.ai.constant.MessageRole;
import com.huumod.ai.constant.MessageStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessageResponse {

    String id;
    String conversationId;
    MessageRole role;
    String content;
    MessageStatus status;
    Instant createdDate;
}