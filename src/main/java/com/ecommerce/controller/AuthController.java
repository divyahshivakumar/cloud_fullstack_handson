package com.ecommerce.controller;

import com.ecommerce.dto.Dtos.*;
import com.ecommerce.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Login, logout and guest session management")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "User login (registered or guest)")
    public ResponseEntity<AuthTokenResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout current user")
    public ResponseEntity<Void> logout() {
        // JWT is stateless — client discards the token
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/guest")
    @Operation(summary = "Create a guest session")
    public ResponseEntity<AuthTokenResponse> guest() {
        return ResponseEntity.ok(authService.guestSession());
    }
}
