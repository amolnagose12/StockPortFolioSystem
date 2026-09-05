package com.stockportfolio.service.impl;

import com.stockportfolio.entity.User;
import com.stockportfolio.repository.UserRepository;
import com.stockportfolio.util.MessageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Spring Security {@link UserDetailsService} implementation.
 * <p>
 * Bridges the application database layer with the Spring Security authentication system
 * by loading user credentials and authorities by username or email.
 * Uses {@link MessageUtil} to dynamically resolve error messages.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final MessageUtil messageUtil;

    /**
     * Loads a user by either username or email address.
     * <p>
     * <b>Step-by-step logic:</b>
     * <ol>
     *   <li>Searches {@link UserRepository} by username.</li>
     *   <li>If not found, falls back to searching by email.</li>
     *   <li>Throws {@link UsernameNotFoundException} if neither matches.</li>
     *   <li>Converts user entity roles into Spring Security {@link SimpleGrantedAuthority} objects.</li>
     *   <li>Returns a standard Spring Security {@link UserDetails} instance.</li>
     * </ol>
     * </p>
     *
     * @param usernameOrEmail user identifier (username or email address)
     * @return {@link UserDetails} populated with username, password hash, and authorities
     * @throws UsernameNotFoundException if user record does not exist
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        /*
         * 1. Query user by username or email using Java 8 Optional chaining
         */
        User user = userRepository.findByUsername(usernameOrEmail)
                .or(() -> userRepository.findByEmail(usernameOrEmail))
                .orElseThrow(() -> new UsernameNotFoundException(messageUtil.getMessage("auth.user.not.found.identifier", usernameOrEmail)));

        /*
         * 2. Map domain roles to Spring Security GrantedAuthority list
         */
        List<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.name()))
                .collect(Collectors.toList());

        /*
         * 3. Construct and return Spring Security User object
         */
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),
                true,
                true,
                true,
                authorities
        );
    }
}
