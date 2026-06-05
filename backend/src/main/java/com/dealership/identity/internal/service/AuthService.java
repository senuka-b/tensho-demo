package com.dealership.identity.internal.service;

import com.dealership.identity.internal.dto.UserResponse;

/**
 * Registration, login and current-user lookup.
 */
public interface AuthService {

    UserResponse register(String email, String password);

    /** @return the issued JWT together with the user it represents */
    LoginResult login(String email, String password);

    UserResponse me(Long userId);

    record LoginResult(String token, UserResponse user) {
    }
}
