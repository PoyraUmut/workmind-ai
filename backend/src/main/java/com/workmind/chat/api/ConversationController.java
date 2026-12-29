package com.workmind.chat.api;

import com.workmind.chat.infrastructure.ConversationRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {

    private final ConversationRepository conversationRepository;

    public ConversationController(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    @GetMapping
    public List<ConversationSummary> list(@AuthenticationPrincipal Jwt jwt) {
        return conversationRepository.findAll(
                UUID.fromString(jwt.getClaimAsString("organization_id")),
                UUID.fromString(jwt.getClaimAsString("user_id"))
        );
    }

    @GetMapping("/{conversationId}/messages")
    public List<ConversationMessageResponse> messages(@PathVariable UUID conversationId,
                                                       @AuthenticationPrincipal Jwt jwt) {
        return conversationRepository.findMessages(
                conversationId,
                UUID.fromString(jwt.getClaimAsString("organization_id")),
                UUID.fromString(jwt.getClaimAsString("user_id"))
        );
    }
}
