package com.example.vms.RestController;

import com.example.vms.model.dto.auth.AuthRequest;
import com.example.vms.model.dto.auth.AuthResponse;
import com.example.vms.model.dto.auth.RegisterRequest;
import com.example.vms.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "API for Authentication")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Registers a new user account.
     *
     * @param request registration details
     * @return HTTP 201 Created
     */
    @Operation(summary = "Register a New User")
    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @Valid @RequestBody RegisterRequest request) {

        authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * Authenticates a user and returns a JWT access token.
     *
     * @param request authentication credentials
     * @return authentication response containing JWT
     */
    @Operation(summary = "Login with User Credentials")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthRequest request) {

        AuthResponse response = authService.authenticate(request);

        return ResponseEntity.ok(response);
    }
}
