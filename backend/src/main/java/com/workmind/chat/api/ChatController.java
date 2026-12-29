package com.workmind.chat.api;

import com.workmind.chat.application.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/chat", produces = MediaType.APPLICATION_JSON_VALUE)
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ChatResponse chat(@Valid @RequestBody ChatRequest request,
                             @AuthenticationPrincipal Jwt jwt) {
        UUID organizationId = UUID.fromString(jwt.getClaimAsString("organization_id"));
        UUID userId = UUID.fromString(jwt.getClaimAsString("user_id"));
        return chatService.reply(request.message(), organizationId, userId, request.conversationId());
    }
}
