package com.huumod.ai.controller;

import com.huumod.ai.dto.ApiResponse;
import com.huumod.ai.dto.request.ChatMessageRequest;
import com.huumod.ai.dto.response.ChatTurnResponse;
import com.huumod.ai.service.ChatService;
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