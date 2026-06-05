package com.dealership.identity.internal.controller;

import com.dealership.identity.internal.dto.LoginRequest;
import com.dealership.identity.internal.dto.RegisterRequest;
import com.dealership.identity.internal.dto.UserPrincipal;
import com.dealership.identity.internal.dto.UserResponse;
import com.dealership.identity.internal.service.AuthService;
import com.dealership.identity.internal.web.JwtCookieAuthenticationFilter;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Cookie-based authentication: login sets the JWT as an httpOnly
 * {@code accessToken} cookie (never in the response body); logout clears it.
 */
@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final AuthService authService;
    private final Duration cookieMaxAge;

    AuthController(AuthService authService, @Value("${app.security.jwt-expiry}") Duration cookieMaxAge) {
        this.authService = authService;
        this.cookieMaxAge = cookieMaxAge;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request.email(), request.password());
    }

    @PostMapping("/login")
    ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthService.LoginResult result = authService.login(request.email(), request.password());
        ResponseCookie cookie = ResponseCookie.from(JwtCookieAuthenticationFilter.COOKIE_NAME, result.token())
                .httpOnly(true)
                .secure(false) // dev/prototype: enable behind TLS
                .path("/")
                .sameSite("Lax")
                .maxAge(cookieMaxAge)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(result.user());
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout() {
        ResponseCookie cookie = ResponseCookie.from(JwtCookieAuthenticationFilter.COOKIE_NAME, "")
                .httpOnly(true)
                .path("/")
                .sameSite("Lax")
                .maxAge(0)
                .build();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @GetMapping("/me")
    UserResponse me(@AuthenticationPrincipal UserPrincipal principal) {
        return authService.me(principal.id());
    }
}
