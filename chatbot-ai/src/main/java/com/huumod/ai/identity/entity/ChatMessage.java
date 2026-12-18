package com.huumod.ai.identity.entity;

import com.huumod.ai.constant.MessageRole;
import com.huumod.ai.constant.MessageStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chat_messages")
@CompoundIndex(
        name = "idx_message_conversation_created",
        def = "{'conversationId': 1, 'createdDate': 1}"
)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessage {

    @MongoId
    String id;

    String conversationId;

    MessageRole role;

    String content;

    MessageStatus status;

    Instant createdDate;
}