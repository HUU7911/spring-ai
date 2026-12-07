package com.huumod.ai.repository;

import com.huumod.ai.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ConversationRepository extends MongoRepository<Conversation, String> {

    Page<Conversation> findAllByUserId(String userId, Pageable pageable);

    Optional<Conversation> findByIdAndUserId(String id, String userId);
}