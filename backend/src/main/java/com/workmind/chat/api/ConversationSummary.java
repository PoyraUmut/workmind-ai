package com.workmind.chat.api;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ConversationSummary(UUID id, String title, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
}
