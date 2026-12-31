package com.carddraft.draftsim.auth.service;

import com.carddraft.draftsim.auth.model.AuthModel;
import com.carddraft.draftsim.auth.model.SessionModel;
import com.carddraft.draftsim.auth.repository.AuthRepository;
import com.carddraft.draftsim.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;


@Service
public class LoginService {

    private static final Duration SESSION_LIFETIME = Duration.ofDays(7);

    private final SecureRandom random = new SecureRandom();
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final AuthRepository authRepository;

    public LoginService(PasswordEncoder passwordEncoder, UserRepository userRepository, AuthRepository authRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.authRepository = authRepository;
    }

    public SessionModel login(String username, String password) {
        // Same error for unknown user and wrong password, so usernames cannot be probed
        AuthModel user = userRepository.findByUsername(username)
                .filter(found -> passwordEncoder.matches(password, found.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid username or password"));

        SessionModel session = new SessionModel();
        session.setUserId(user.getId());
        session.setToken(newToken());
        session.setExpiresAt(Instant.now().plus(SESSION_LIFETIME));

        return authRepository.save(session);
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
