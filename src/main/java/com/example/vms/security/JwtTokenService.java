package com.example.vms.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class JwtTokenService {
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    @Value("${jwt.expiration}")
    private Duration jwtExpiration;

    /**
     * Generates a JWT token for the authenticated user.
     *
     * @param authentication the authenticated user's authentication details
     * @return the generated JWT token
     */
    public String generateToken(Authentication authentication) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("self")
                .issuedAt(now)
                .expiresAt(now.plus(jwtExpiration))
                .subject(authentication.getName())
                .build();

        var encoderParameters = JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        );

        return encoder.encode(encoderParameters).getTokenValue();
    }

    /**
     * Extracts the expiration time from a JWT token.
     *
     * @param token the JWT token to decode
     * @return the expiration time in milliseconds since the epoch
     */
    public Long extractExpirationTime(String token) {
        Jwt jwt = decoder.decode(token);
        Instant expiration = jwt.getExpiresAt();

        return expiration.toEpochMilli();
    }
}
