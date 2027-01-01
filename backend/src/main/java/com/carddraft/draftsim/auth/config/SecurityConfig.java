package com.carddraft.draftsim.auth.config;

import com.carddraft.draftsim.auth.repository.UserRepository;
import com.carddraft.draftsim.users.AppUserBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final int REMEMBER_ME_SECONDS = 7 * 24 * 60 * 60;

    // Loads users from the database, for remember-me, form login and HTTP Basic
    @Bean
    public UserDetailsService userDetailsService(UserRepository users) {
        return username -> users.findByUsername(username)
                .map(user -> AppUserBuilder.from(user).build())
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));
    }

    // Without REMEMBER_ME_KEY a random key is used, so a restart signs everyone out
    @Bean
    public TokenBasedRememberMeServices rememberMeServices(
            @Value("${REMEMBER_ME_KEY:${random.uuid}}") String key, UserDetailsService userDetailsService) {
        TokenBasedRememberMeServices services = new TokenBasedRememberMeServices(key, userDetailsService);
        services.setTokenValiditySeconds(REMEMBER_ME_SECONDS);
        // LoginController decides when to issue the cookie; the JSON body has no request parameter to check
        services.setAlwaysRemember(true);
        // Keeps other sites from sending the cookie with their POSTs, since CSRF protection is off
        services.setCookieCustomizer(cookie -> cookie.setAttribute("SameSite", "Lax"));
        return services;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, TokenBasedRememberMeServices rememberMeServices) throws Exception {
        http
                // The remember-me cookie is SameSite=Lax, which blocks cross-site POSTs
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/Login", "/auth/login", "/auth/register", "/error").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(f -> f
                        .loginPage("/login").permitAll()
                )
                .httpBasic(Customizer.withDefaults())
                .logout(logout -> logout
                        .logoutSuccessUrl("/Login")
                        .deleteCookies("JSESSIONID")
                )
                .rememberMe(rememberMe -> rememberMe
                        .key(rememberMeServices.getKey())
                        .rememberMeServices(rememberMeServices)
                )
                .sessionManagement(session -> session
                        .maximumSessions(1)
                        .expiredUrl("/login?expired=true")
                );
        return http.build();
    }

    @Bean
    public CookieSerializer cookieSerializer() {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        serializer.setCookieName("SESSION"); // Default is "SESSION"
        return serializer;
    }
}
