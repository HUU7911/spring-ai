package com.huumod.ai.chat.repository;

import com.huumod.ai.constant.MessageStatus;
import com.huumod.ai.chat.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {

    List<ChatMessage> findTop20ByConversationIdAndStatusOrderByCreatedDateDesc(String conversationId, MessageStatus status);

    Page<ChatMessage> findAllByConversationIdOrderByCreatedDateAsc(String conversationId, Pageable pageable);

    void deleteAllByConversationId(String conversationId);
}