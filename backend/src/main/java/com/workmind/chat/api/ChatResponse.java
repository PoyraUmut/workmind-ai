package com.workmind.chat.api;

import java.util.List;
import java.util.UUID;

public record ChatResponse(UUID conversationId, String answer, List<Citation> citations) {

    public record Citation(String sourceId, UUID documentId, String filename, int pageNumber) {
    }
}
