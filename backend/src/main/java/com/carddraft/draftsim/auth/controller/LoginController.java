package com.carddraft.draftsim.auth.controller;


import com.carddraft.draftsim.auth.model.SessionModel;
import com.carddraft.draftsim.auth.service.LoginService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Instant;

@Controller
public class LoginController {

    public record LoginRequest(String username, String password) {}

    public record LoginResponse(String token, Instant expiresAt) {}

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/auth/login")
    @ResponseBody
    public LoginResponse login(@RequestBody LoginRequest request) {
        SessionModel session = loginService.login(request.username(), request.password());
        return new LoginResponse(session.getToken(), session.getExpiresAt());
    }

}
