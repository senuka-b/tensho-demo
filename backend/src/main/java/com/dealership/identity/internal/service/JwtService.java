package com.dealership.identity.internal.service;

import com.dealership.identity.internal.dto.UserPrincipal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/**
 * Minimal HS256 JWT implementation — sign and verify only, no third-party JWT
 * dependency. Tokens carry the user id, email and role; expiry is checked on
 * every parse. Signatures are compared constant-time.
 */
@Service
public class JwtService {

    private static final String HEADER_B64 = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    private final byte[] secret;
    private final Duration expiry;
    private final ObjectMapper objectMapper;

    JwtService(@Value("${app.security.jwt-secret}") String secret,
            @Value("${app.security.jwt-expiry}") Duration expiry,
            ObjectMapper objectMapper) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expiry = expiry;
        this.objectMapper = objectMapper;
    }

    public String issue(UserPrincipal principal) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", String.valueOf(principal.id()));
        payload.put("email", principal.email());
        payload.put("role", principal.role());
        payload.put("exp", Instant.now().plus(expiry).getEpochSecond());
        String payloadB64 = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(objectMapper.writeValueAsString(payload).getBytes(StandardCharsets.UTF_8));
        String signingInput = HEADER_B64 + "." + payloadB64;
        return signingInput + "." + sign(signingInput);
    }

    public Optional<UserPrincipal> verify(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }
        String signingInput = parts[0] + "." + parts[1];
        byte[] expected = sign(signingInput).getBytes(StandardCharsets.UTF_8);
        byte[] actual = parts[2].getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, actual)) {
            return Optional.empty();
        }
        try {
            byte[] payloadJson = Base64.getUrlDecoder().decode(parts[1]);
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = objectMapper.readValue(payloadJson, Map.class);
            long exp = ((Number) payload.get("exp")).longValue();
            if (Instant.now().getEpochSecond() >= exp) {
                return Optional.empty();
            }
            return Optional.of(new UserPrincipal(
                    Long.parseLong((String) payload.get("sub")),
                    (String) payload.get("email"),
                    (String) payload.get("role")));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private String sign(String input) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            byte[] signature = mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception e) {
            throw new IllegalStateException("JWT signing failed", e);
        }
    }
}
