package com.huumod.ai.service;

import com.huumod.ai.dto.PageResponse;
import com.huumod.ai.dto.request.ConversationRequest;
import com.huumod.ai.dto.response.ConversationResponse;
import com.huumod.ai.entity.Conversation;
import com.huumod.ai.exception.AppException;
import com.huumod.ai.exception.ErrorCode;
import com.huumod.ai.mapper.ConversationMapper;
import com.huumod.ai.repository.ChatMessageRepository;
import com.huumod.ai.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private static final String DEFAULT_TITLE = "New conversation";

    private final ConversationMapper conversationMapper;
    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;

    @Value("${spring.ai.google.genai.chat.model:gemini-flash-lite-latest}")
    private String model;

    public ConversationResponse create(ConversationRequest request) {
        Instant now = Instant.now();

        Conversation conversation = Conversation.builder()
                .userId(getCurrentUserId())
                .title(StringUtils.hasText(request.getTitle())
                        ? request.getTitle().trim()
                        : DEFAULT_TITLE)
                .model(model)
                .createdDate(now)
                .modifiedDate(now)
                .build();

        return conversationMapper.toConversationResponse(
                conversationRepository.save(conversation)
        );
    }

    public PageResponse<ConversationResponse> getMyConversations(int page, int size) {
        validatePage(page, size);

        var conversations = conversationRepository.findAllByUserId(
                getCurrentUserId(),
                PageRequest.of(
                        page,
                        size,
                        Sort.by(Sort.Direction.DESC, "modifiedDate")
                )
        );

        PageResponse<ConversationResponse> response = new PageResponse<>();
        response.setCurrentPage(conversations.getNumber());
        response.setPageSize(conversations.getSize());
        response.setTotalPages(conversations.getTotalPages());
        response.setTotalElements(conversations.getTotalElements());
        response.setData(
                conversationMapper.toConversationResponseList(conversations.getContent())
        );

        return response;
    }

    public ConversationResponse getById(String id) {
        return conversationMapper.toConversationResponse(
                getOwnedConversation(id)
        );
    }

    public ConversationResponse update(String id, ConversationRequest request) {
        Conversation conversation = getOwnedConversation(id);

        if (!StringUtils.hasText(request.getTitle())) {
            throw new IllegalArgumentException("Conversation title must not be blank");
        }

        conversation.setTitle(request.getTitle().trim());
        conversation.setModifiedDate(Instant.now());

        return conversationMapper.toConversationResponse(
                conversationRepository.save(conversation)
        );
    }

    public void delete(String id) {
        Conversation conversation = getOwnedConversation(id);

        chatMessageRepository.deleteAllByConversationId(conversation.getId());
        conversationRepository.delete(conversation);
    }

    public Conversation getOwnedConversation(String id) {
        return conversationRepository.findByIdAndUserId(id, getCurrentUserId())
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));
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