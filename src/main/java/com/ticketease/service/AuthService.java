package com.ticketease.service;

import com.ticketease.dto.UserRegisterRequest;
import com.ticketease.dto.UserRegisterResponse;
import com.ticketease.exception.UsernameAlreadyExistsException;
import com.ticketease.model.User;
import com.ticketease.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // // BCrypt bean from SecurityConfig

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserRegisterResponse register(UserRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UsernameAlreadyExistsException(request.getUsername());
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword()); // gets plain password from json body and Bcrypts
        User user = User.builder()  // building an object to process with jpa via repository and save in DataBase
                .username(request.getUsername())
                .password(encodedPassword)
                .role(request.getRole())
                .build();
        User saved = userRepository.save(user);  // JPA save via repository layer
        return UserRegisterResponse.builder()    // response with id, username, role
                .id(saved.getId())
                .username(saved.getUsername())
                .role(saved.getRole())
                .build();
    }
}
