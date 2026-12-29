package com.workmind.tool.api;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PendingLeaveRequestResponse(
        UUID id,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        OffsetDateTime expiresAt,
        String status,
        UUID leaveRequestId
) {
}
