package com.example.vms.model.dto.auth;

public record AuthResponse(String token,
                           String email,
                           Long expiresAt) {
}
