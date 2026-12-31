package com.carddraft.draftsim.auth.service;

import com.carddraft.draftsim.auth.model.AuthModel;
import com.carddraft.draftsim.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Optional;


@Service
public class RegistrationService {

    // BCrypt cannot hash anything longer
    private static final int MAX_PASSWORD_BYTES = 72;

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;


    public RegistrationService(PasswordEncoder passwordEncoder1, UserRepository userRepository1) {
        this.passwordEncoder = passwordEncoder1;
        this.userRepository = userRepository1;
    }

    public PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public AuthModel Register(Optional<String> email, String username, String password) {

        // The users table requires an email
        String address = email.filter(value -> !value.isBlank())
                .orElseThrow(() -> badRequest("email is required"));
        if (username == null || username.isBlank()) {
            throw badRequest("username is required");
        }
        if (password == null || password.isBlank()) {
            throw badRequest("password is required");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw badRequest("password is too long");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "username is taken, try something else");
        }
        if (userRepository.existsByEmail(address)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "email is already registered");
        }

        AuthModel user = new AuthModel();
        user.setEmail(address);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));

        return userRepository.save(user);
    }

    private static ResponseStatusException badRequest(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}
