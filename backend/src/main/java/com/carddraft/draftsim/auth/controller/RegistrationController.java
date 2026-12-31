package com.carddraft.draftsim.auth.controller;

import com.carddraft.draftsim.auth.model.AuthModel;
import com.carddraft.draftsim.auth.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.Optional;
import java.util.UUID;

@Controller
public class RegistrationController {

    public record RegisterRequest(String email, String username, String password) {}

    public record RegisterResponse(UUID id, String username, String email) {}

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    @ResponseBody
    public RegisterResponse register(@RequestBody RegisterRequest request) {
        AuthModel user = registrationService.Register(
                Optional.ofNullable(request.email()), request.username(), request.password());
        return new RegisterResponse(user.getId(), user.getUsername(), user.getEmail());
    }

}
