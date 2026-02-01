package com.ticketease.config;

import com.ticketease.model.User;
import com.ticketease.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Loads users from the database by username and adapts them for Spring Security.
 * <ul>
 *   <li>Implements {@link UserDetailsService}.</li>
 *   <li>Loads {@link com.ticketease.model.User} by username via {@link com.ticketease.repository.UserRepository}.</li>
 *   <li>Maps each {@link com.ticketease.model.enums.Role} to a Spring Security authority
 *       (e.g. {@code ROLE_USER}, {@code ROLE_ADMIN}) using {@link org.springframework.security.core.authority.SimpleGrantedAuthority}.</li>
 * </ul>
 *
 * <p><b>How Spring uses this during login (HTTP Basic):</b></p>
 * <ol>
 *   <li>Client sends {@code Authorization: Basic <base64(username:password)>}.</li>
 *   <li>Spring's {@code BasicAuthenticationFilter} decodes the header and extracts username and password.</li>
 *   <li>The authentication manager looks up the configured {@code UserDetailsService} (this bean) and calls
 *       {@link #loadUserByUsername(String)} with that username.</li>
 *   <li>We load the user from the DB, map it to {@link UserDetails} (username, password hash, authorities), and return it.</li>
 *   <li>Spring compares the supplied password with the one in {@code UserDetails} using the {@code PasswordEncoder}
 *       (e.g. BCrypt). If they match, it builds an {@code Authentication} with those authorities and stores it
 *       in the security context for the request.</li>
 *   <li>Access control (e.g. {@code hasRole("ADMIN")}) checks those authorities.</li>
 * </ol>
 * CustomUserDetailsService is the class that tells Spring Security
 * “how to find a user and what they’re allowed to do” when someone(ADMIN or USER) logs in.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {  // UserDetailsService is an interface

    @Autowired
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override //UserDetailsService is a Spring Security interface with one method: UserDetails loadUserByUsername(String username) CustomUserDetailsService implements it.
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username) //userRepository because it can talk to DB.
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        String authority = "ROLE_" + user.getRole().name();
        return org.springframework.security.core.userdetails.User.builder() //this is for identifying the registered user creating obj for authentication & authorization.
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority(authority))) //It tells Spring Security what permissions / role this user has.
                .build();
    }
}

//Login request
//     ↓
//Spring Security
//      ↓
//loadUserByUsername()
//     ↓
//User entity from DB
//  ↓
// Convert to Security User
//     ↓
//Check password + role
