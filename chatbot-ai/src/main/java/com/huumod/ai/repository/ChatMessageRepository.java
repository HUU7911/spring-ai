package com.huumod.ai.repository;

import com.huumod.ai.constant.MessageStatus;
import com.huumod.ai.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {

    List<ChatMessage> findTop20ByConversationIdAndStatusOrderByCreatedDateDesc(
            String conversationId,
            MessageStatus status
    );

    Page<ChatMessage> findAllByConversationIdOrderByCreatedDateAsc(
            String conversationId,
            Pageable pageable
    );

    void deleteAllByConversationId(String conversationId);
}