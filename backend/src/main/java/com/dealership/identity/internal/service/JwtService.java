package com.dealership.identity.internal.service;

import com.dealership.identity.UserPrincipal;
import java.util.Optional;

/**
 * Issues and verifies the JWTs carried by the {@code accessToken} cookie.
 */
public interface JwtService {

    String issue(UserPrincipal principal);

    Optional<UserPrincipal> verify(String token);
}
