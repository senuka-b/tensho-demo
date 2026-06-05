package com.dealership.identity;

/**
 * The authenticated user as carried in the security context, decoded from the
 * JWT cookie. Part of the identity module's published API — other modules
 * consume it from controller method signatures.
 */
public record UserPrincipal(Long id, String email, String role) {
}
