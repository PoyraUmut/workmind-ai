package com.workmind.chat.api;

import com.workmind.tool.api.PendingLeaveRequestResponse;

import java.util.List;
import java.util.UUID;

public record ChatResponse(
        UUID conversationId,
        String answer,
        List<Citation> citations,
        List<PendingLeaveRequestResponse> pendingActions
) {

    public ChatResponse(UUID conversationId, String answer, List<Citation> citations) {
        this(conversationId, answer, citations, List.of());
    }

    public record Citation(String sourceId, UUID documentId, String filename, int pageNumber) {
    }
}
