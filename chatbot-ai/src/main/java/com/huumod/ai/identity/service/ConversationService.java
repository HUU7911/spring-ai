package com.huumod.ai.identity.service;

import com.huumod.ai.common.PageResponse;
import com.huumod.ai.identity.dto.request.ConversationRequest;
import com.huumod.ai.identity.dto.response.ConversationResponse;
import com.huumod.ai.identity.entity.Conversation;
import com.huumod.ai.exception.AppException;
import com.huumod.ai.exception.ErrorCode;
import com.huumod.ai.identity.mapper.ConversationMapper;
import com.huumod.ai.identity.repository.ChatMessageRepository;
import com.huumod.ai.identity.repository.ConversationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversationService {

    @NonFinal
    static String DEFAULT_TITLE = "New conversation";

    final ConversationMapper conversationMapper;
    final ConversationRepository conversationRepository;
    final ChatMessageRepository chatMessageRepository;

    @Value("${spring.ai.google.genai.chat.model:gemini-flash-lite-latest}")
    private String model;

    public ConversationResponse create(ConversationRequest request) {

        Conversation conversation = Conversation.builder()
                .userId(getCurrentUserId())
                .title(StringUtils.hasText(request.getTitle())
                        ? request.getTitle().trim()
                        : DEFAULT_TITLE)
                .model(model)
                .createdDate(Instant.now())
                .modifiedDate(Instant.now())
                .build();

        conversation = conversationRepository.save(conversation);

        return conversationMapper.toConversationResponse(conversation);
    }

    public PageResponse<ConversationResponse> getMyConversations(int page, int size) {validatePage(page, size);

        Sort sort = Sort.by("modifiedDate").descending();
        Pageable pageable = PageRequest.of(page-1, size, sort);
        var conversations = conversationRepository.findAllByUserId(getCurrentUserId(), pageable);

        PageResponse<ConversationResponse> response = new PageResponse<>();
        response.setCurrentPage(conversations.getNumber());
        response.setPageSize(conversations.getSize());
        response.setTotalPages(conversations.getTotalPages());
        response.setTotalElements(conversations.getTotalElements());
        response.setData(conversationMapper.toConversationResponseList(conversations.getContent()));

        return response;
    }

    public ConversationResponse getById(String id) {
        return conversationMapper.toConversationResponse(getOwnedConversation(id));
    }

    public ConversationResponse update(String id, ConversationRequest request) {
        Conversation conversation = getOwnedConversation(id);

        if (!StringUtils.hasText(request.getTitle())) {
            throw new IllegalArgumentException("Conversation title must not be blank");
        }

        conversation.setTitle(request.getTitle().trim());
        conversation.setModifiedDate(Instant.now());

        return conversationMapper.toConversationResponse(conversationRepository.save(conversation));
    }

    public void delete(String id) {
        Conversation conversation = getOwnedConversation(id);

        chatMessageRepository.deleteAllByConversationId(conversation.getId());
        conversationRepository.delete(conversation);
    }

    public Conversation getOwnedConversation(String id) {
        return conversationRepository.findByIdAndUserId(id, getCurrentUserId()).orElseThrow(
                () -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));
    }

    private String getCurrentUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        return authentication.getName();
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination parameters");
        }
    }

    public void saveConversation(Conversation conversation) {
        conversationRepository.save(conversation);
    }
}