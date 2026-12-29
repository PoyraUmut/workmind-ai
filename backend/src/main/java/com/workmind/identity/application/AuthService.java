package com.workmind.identity.application;

import com.workmind.identity.api.AuthLoginRequest;
import com.workmind.identity.api.AuthRegisterRequest;
import com.workmind.identity.api.AuthResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class AuthService {

    private static final long TOKEN_LIFETIME_SECONDS = 3600;

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    @Transactional
    public AuthResponse register(AuthRegisterRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must not exceed 72 UTF-8 bytes.");
        }
        String email = normalizeEmail(request.email());
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM app_users WHERE email = ?)",
                Boolean.class,
                email
        );
        if (Boolean.TRUE.equals(exists)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        UUID organizationId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        jdbcTemplate.update(
                "INSERT INTO organizations (id, name, created_at) VALUES (?, ?, ?)",
                organizationId, request.organizationName().trim(), now
        );
        jdbcTemplate.update("""
                INSERT INTO app_users (id, organization_id, full_name, email, password_hash, role, created_at)
                VALUES (?, ?, ?, ?, ?, 'OWNER', ?)
                """,
                userId, organizationId, request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), now
        );
        return issueToken(userId, organizationId, email, "OWNER");
    }

    public AuthResponse login(AuthLoginRequest request) {
        String email = normalizeEmail(request.email());
        List<Account> accounts = jdbcTemplate.query("""
                SELECT id, organization_id, email, password_hash, role
                FROM app_users
                WHERE email = ?
                """,
                (resultSet, rowNumber) -> new Account(
                        UUID.fromString(resultSet.getString("id")),
                        UUID.fromString(resultSet.getString("organization_id")),
                        resultSet.getString("email"),
                        resultSet.getString("password_hash"),
                        resultSet.getString("role")
                ),
                email
        );
        if (accounts.isEmpty() || !passwordEncoder.matches(request.password(), accounts.getFirst().passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        }
        Account account = accounts.getFirst();
        return issueToken(account.userId(), account.organizationId(), account.email(), account.role());
    }

    private AuthResponse issueToken(UUID userId, UUID organizationId, String email, String role) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("workmind-ai")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(TOKEN_LIFETIME_SECONDS))
                .subject(email)
                .claim("user_id", userId.toString())
                .claim("organization_id", organizationId.toString())
                .claim("role", role)
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        return new AuthResponse(token, "Bearer", TOKEN_LIFETIME_SECONDS, userId, organizationId, role);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private record Account(UUID userId, UUID organizationId, String email, String passwordHash, String role) {
    }
}
