package com.dealership.identity.internal.dto;

/**
 * The authenticated user as carried in the security context, decoded from the
 * JWT cookie — no database round-trip per request.
 */
public record UserPrincipal(Long id, String email, String role) {
}
