package com.huumod.ai.chat.controller;

import com.huumod.ai.common.ApiResponse;
import com.huumod.ai.identity.dto.request.ChatMessageRequest;
import com.huumod.ai.identity.dto.response.ChatTurnResponse;
import com.huumod.ai.identity.service.ChatService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatController {

    ChatService chatService;

    @PostMapping
    public ApiResponse<ChatTurnResponse> chat(@Valid @RequestBody ChatMessageRequest request) {
        return ApiResponse.<ChatTurnResponse>builder()
                .results(chatService.chat(request))
                .build();
    }
}