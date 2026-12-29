package com.workmind.identity.api;

import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UUID userId,
        UUID organizationId,
        String role
) {
}
