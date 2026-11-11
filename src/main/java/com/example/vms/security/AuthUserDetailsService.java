package com.example.vms.security;

import com.example.vms.persistence.entity.UserEntity;
import com.example.vms.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads a user's details by their email.
     *
     * This method retrieves a {@link UserEntity} from the database using the provided email.
     * If the email is not found, a {@link UsernameNotFoundException} is thrown.
     * The retrieved {@link UserEntity} is then converted into an {@link AuthUser} object,
     * which implements {@link UserDetails}.

     * @param email the email of the user to be loaded
     * @return a {@link UserDetails} object containing the user's details
     * @throws UsernameNotFoundException if no user is found with the given username
     */

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        Optional<UserEntity> userEntityOptional = userRepository.findByEmail(normalizedEmail);

        userEntityOptional.orElseThrow(() -> {
                    log.debug("User not found with email: {}", normalizedEmail);

                    return new UsernameNotFoundException(
                            "User not found with email: " + normalizedEmail
                    );
                });

        UserEntity userEntity = userEntityOptional.get();
        return new AuthUser(userEntity);
    }
}
