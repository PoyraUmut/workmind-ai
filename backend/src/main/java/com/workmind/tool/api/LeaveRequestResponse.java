package com.workmind.tool.api;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LeaveRequestResponse(
        UUID id,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        String status,
        OffsetDateTime createdAt
) {
}
