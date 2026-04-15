package com.aarah.backend.security;

import com.aarah.backend.user.entity.User;
import com.aarah.backend.user.enums.UserStatus;
import com.aarah.backend.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * CustomUserDetailsService
 *
 * Loads user details from the database for Spring Security.
 * This service is used by authentication filters to retrieve
 * user information during authentication.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Constructor injection.
     *
     * @param userRepository user repository
     */
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Loads a user from the database by email.
     *
     * @param email user email
     * @return UserDetails object
     * @throws UsernameNotFoundException if user does not exist
     */
    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .disabled(user.getStatus() != UserStatus.ACTIVE)
                .authorities("ROLE_" + user.getRole().getName())
                .build();
    }
}