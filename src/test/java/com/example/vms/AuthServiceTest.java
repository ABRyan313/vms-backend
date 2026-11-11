package com.example.vms;

import com.example.vms.exception.custom.DuplicateResourceException;
import com.example.vms.exception.custom.InvalidCredentialsException;
import com.example.vms.model.dto.auth.AuthRequest;
import com.example.vms.model.dto.auth.AuthResponse;
import com.example.vms.model.dto.auth.RegisterRequest;
import com.example.vms.persistence.entity.UserEntity;
import com.example.vms.persistence.repository.UserRepository;
import com.example.vms.security.JwtTokenService;
import com.example.vms.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenService jwtTokenService;

    @InjectMocks
    private AuthService authService;


    // =========================
    // Registration Tests
    // =========================

    @Test
    void register_shouldSaveUserSuccessfully() {

        RegisterRequest request =
                new RegisterRequest(" TEST@EXAMPLE.COM ", "password123");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        authService.register(request);

        ArgumentCaptor<UserEntity> captor =
                ArgumentCaptor.forClass(UserEntity.class);

        verify(userRepository).save(captor.capture());

        UserEntity savedUser = captor.getValue();

        assertEquals("test@example.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());

        verify(passwordEncoder).encode("password123");
    }


    @Test
    void register_shouldThrowExceptionWhenEmailExists() {

        RegisterRequest request =
                new RegisterRequest("test@example.com", "password123");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(UserEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
    }


    // =========================
    // Authentication Tests
    // =========================

    @Test
    void authenticate_shouldReturnAuthResponseWhenCredentialsAreValid() {

        AuthRequest request =
                new AuthRequest(" TEST@EXAMPLE.COM ", "password123");

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "test@example.com",
                        null
                );

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);

        when(jwtTokenService.generateToken(authentication))
                .thenReturn("jwt-token");

        when(jwtTokenService.extractExpirationTime("jwt-token"))
                .thenReturn(1800000000000L);

        AuthResponse response = authService.authenticate(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.token());
        assertEquals("test@example.com", response.email());
        assertEquals(1800000000000L, response.expiresAt());

        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(jwtTokenService).generateToken(authentication);
        verify(jwtTokenService).extractExpirationTime("jwt-token");
    }


    @Test
    void authenticate_shouldThrowInvalidCredentialsWhenAuthenticationFails() {

        AuthRequest request =
                new AuthRequest("test@example.com", "wrongPassword");

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate(request)
        );

        verify(jwtTokenService, never()).generateToken(any());
    }
}
