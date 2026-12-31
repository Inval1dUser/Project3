package com.carddraft.draftsim.auth.service;

import com.carddraft.draftsim.auth.model.AuthModel;
import com.carddraft.draftsim.auth.repository.AuthRepository;
import com.carddraft.draftsim.auth.repository.UserRepository;
import com.carddraft.draftsim.users.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public AuthService(AuthRepository authRepository1, PasswordEncoder passwordEncoder1, UserRepository userRepository1) {
        this.authRepository = authRepository1;
        this.passwordEncoder = passwordEncoder1;
        this.userRepository = userRepository1;
    }


    public User Register(String email, String username, String password) {

        if (userRepository.findByUsername(username)) {
            throw new IllegalArgumentException("username is taken, try something else");
        }

        String hashedPassword = passwordEncoder.encode(password);

        User user = new User(username, hashedPassword);

        userRepository.save(user);

        return user;
    }

    /**
    public User Login(String username, String password) {

    }
    **/
}
