package com.dealership.identity.internal.service;

import com.dealership.identity.internal.dto.UserPrincipal;
import com.dealership.identity.internal.dto.UserResponse;
import com.dealership.identity.internal.entity.AppUser;
import com.dealership.identity.internal.entity.UserRole;
import com.dealership.identity.internal.repository.AppUserRepository;
import com.dealership.shared.ConflictException;
import com.dealership.shared.NotFoundException;
import java.util.Locale;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UserResponse register(String email, String password) {
        String normalized = email.toLowerCase(Locale.ROOT).trim();
        if (users.existsByEmail(normalized)) {
            throw new ConflictException("An account with this email already exists");
        }
        AppUser user = users.save(new AppUser(normalized, passwordEncoder.encode(password), UserRole.CUSTOMER));
        return UserResponse.from(user);
    }

    /** @return the issued JWT together with the user it represents */
    public LoginResult login(String email, String password) {
        AppUser user = users.findByEmail(email.toLowerCase(Locale.ROOT).trim())
                .filter(found -> passwordEncoder.matches(password, found.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        String token = jwtService.issue(new UserPrincipal(user.getId(), user.getEmail(), user.getRole().name()));
        return new LoginResult(token, UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return users.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("User no longer exists"));
    }

    public record LoginResult(String token, UserResponse user) {
    }
}
