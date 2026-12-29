package com.workmind.chat.api;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ConversationMessageResponse(UUID id, String role, String content, OffsetDateTime createdAt,
                                          List<ChatResponse.Citation> citations) {
}
