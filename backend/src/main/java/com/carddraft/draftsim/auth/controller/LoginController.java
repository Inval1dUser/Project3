package com.carddraft.draftsim.auth.controller;


import com.carddraft.draftsim.auth.model.SessionModel;
import com.carddraft.draftsim.auth.service.LoginService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Instant;

@Controller
public class LoginController {

    public record LoginRequest(String username, String password, Boolean remember) {}

    public record LoginResponse(String token, Instant expiresAt) {}

    private final LoginService loginService;

    private final UserDetailsService userDetailsService;
    private final TokenBasedRememberMeServices rememberMeServices;

    public LoginController(LoginService loginService, UserDetailsService userDetailsService,
                           TokenBasedRememberMeServices rememberMeServices) {
        this.loginService = loginService;
        this.userDetailsService = userDetailsService;
        this.rememberMeServices = rememberMeServices;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/auth/login")
    @ResponseBody
    public LoginResponse login(@RequestBody LoginRequest request,
                               HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        SessionModel session = loginService.login(request.username(), request.password());

        if (Boolean.TRUE.equals(request.remember())) {
            UserDetails user = userDetailsService.loadUserByUsername(request.username());
            rememberMeServices.loginSuccess(servletRequest, servletResponse,
                    UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
        } else {
            // Drops a cookie left over from an earlier sign-in
            rememberMeServices.logout(servletRequest, servletResponse, null);
        }

        return new LoginResponse(session.getToken(), session.getExpiresAt());
    }

}
