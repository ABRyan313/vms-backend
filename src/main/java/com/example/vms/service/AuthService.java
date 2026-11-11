package com.example.vms.service;

import com.example.vms.exception.custom.DuplicateResourceException;
import com.example.vms.exception.custom.InvalidCredentialsException;
import com.example.vms.model.dto.auth.AuthRequest;
import com.example.vms.model.dto.auth.AuthResponse;
import com.example.vms.model.dto.auth.RegisterRequest;
import com.example.vms.persistence.entity.UserEntity;
import com.example.vms.persistence.repository.UserRepository;
import com.example.vms.security.JwtTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
/**
 * Handles user registration and authentication.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    /**
     * Registers a new user with a unique email address.
     *
     * @param request registration details containing email and password
     * @throws DuplicateResourceException if the email is already registered
     */
    @Transactional
    public void register(RegisterRequest request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email is already registered"
            );
        }

        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));

        userRepository.save(user);

        log.info("User registered successfully");
    }

    /**
     * Authenticates a user and generates a JWT access token.
     *
     * @param request authentication details containing email and password
     * @return authentication response containing JWT, email, and expiration
     */
    public AuthResponse authenticate(AuthRequest request) {

        String email = normalizeEmail(request.email());

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    request.password()
                            )
                    );

            return buildAuthResponse(authentication);

        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException();
        }
    }

    /**
     * Generates an authentication response from an authenticated principal.
     *
     * @param authentication authenticated user information
     * @return authentication response containing JWT and expiration
     */
    private AuthResponse buildAuthResponse(Authentication authentication) {

        String token = jwtTokenService.generateToken(authentication);

        Long expiresAt = jwtTokenService.extractExpirationTime(token);

        return new AuthResponse(
                token,
                authentication.getName(),
                expiresAt
        );
    }

    /**
     * Normalizes email addresses consistently.
     *
     * @param email email address to normalize
     * @return normalized email address
     */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
