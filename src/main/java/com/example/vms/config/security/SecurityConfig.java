package com.example.vms.config.security;

import com.example.vms.security.AuthUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@EnableWebSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthUserDetailsService authUserDetailsService;

    /**
     * Configures HTTP security, public authentication endpoints,
     * stateless session management, and JWT resource server support.
     *
     * @param http HttpSecurity configuration
     * @return configured SecurityFilterChain
     * @throws Exception if security configuration fails
     */

    @Bean
    public SecurityFilterChain restApiSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .securityMatcher("/api/**")

                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register"
                        ).permitAll()
                        .anyRequest().authenticated()
                )

                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(withDefaults())
                );

        return http.build();
    }

    /**
     * Creates a bean for password encoding using the BCrypt hashing algorithm.
     *
     * This method returns a {@link BCryptPasswordEncoder} instance with a specified strength.
     * The strength parameter determines the computational complexity of the hashing process.
     *
     * @return a {@link PasswordEncoder} instance configured with BCrypt hashing
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    /**
     * Configures an {@link AuthenticationManager} bean for managing authentication.
     *
     * <p>This method creates a {@link DaoAuthenticationProvider} using the
     * provided {@link UserDetailsService} and configures it with a
     * {@link PasswordEncoder} for password verification.
     *
     * <p>The configured provider is registered with a {@link ProviderManager},
     * which delegates authentication requests to it.
     *
     * @param authUserDetailsService the {@link UserDetailsService} used to load user details
     * @param passwordEncoder the {@link PasswordEncoder} used to verify submitted passwords
     * @return an {@link AuthenticationManager} configured with the DAO authentication provider
     */
    @Bean
    public AuthenticationManager authManager(UserDetailsService authUserDetailsService,
                                             PasswordEncoder passwordEncoder) {
        var authProvider = new DaoAuthenticationProvider(authUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(authProvider);
    }
}
