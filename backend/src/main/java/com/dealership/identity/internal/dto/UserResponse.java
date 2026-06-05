package com.dealership.identity.internal.dto;

import com.dealership.identity.internal.entity.AppUser;

public record UserResponse(Long id, String email, String role) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getRole().name());
    }
}
