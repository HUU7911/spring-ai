package com.huumod.ai.identity.entity;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "conversations")
@CompoundIndexes({
        @CompoundIndex(
                name = "idx_conversation_user_modified",
                def = "{'userId': 1, 'modifiedDate': -1}"
        )
})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Conversation {

    @MongoId
    String id;

    String userId;

    String title;

    String model;

    Instant createdDate;

    Instant modifiedDate;
}