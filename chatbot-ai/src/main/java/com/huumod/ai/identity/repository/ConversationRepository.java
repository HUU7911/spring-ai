package com.huumod.ai.identity.repository;

import com.huumod.ai.identity.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversationRepository extends MongoRepository<Conversation, String> {

    Page<Conversation> findAllByUserId(String userId, Pageable pageable);

    Optional<Conversation> findByIdAndUserId(String id, String userId);
}