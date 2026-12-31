package com.carddraft.draftsim.mycards;

import com.carddraft.draftsim.DraftsimApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Local test launcher for GET /mycards while the team's login work is in progress.
 * Run with "sh mvnw spring-boot:test-run" in backend. Excluded from the main JAR.
 * Uses DB_URL, DB_USERNAME and DB_PASSWORD from the environment or the repo's
 * optional .env file (unquoted Java properties). Automated tests use H2 instead.
 */
@TestConfiguration(proxyBeanMethods = false)
public class MyCardsLocal {

    public static void main(String[] args) {
        SpringApplication.from(DraftsimApplication::main)
                .with(MyCardsLocal.class)
                .run("--server.address=127.0.0.1",
                        "--spring.config.import=optional:file:../.env[.properties]",
                        "--spring.jpa.hibernate.ddl-auto=none",
                        "--spring.sql.init.mode=never",
                        "--spring.jpa.open-in-view=false");
    }

    @Bean
    PasswordEncoder myCardsPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService myCardsUsers(JdbcClient jdbc) {
        return username -> jdbc.sql("""
                SELECT username, password_hash FROM users
                WHERE username = :username AND password_hash IS NOT NULL
                """)
                .param("username", username)
                .query((rs, row) -> User.withUsername(rs.getString("username"))
                        .password(rs.getString("password_hash"))
                        .roles("USER").build())
                .optional()
                .orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
    }

    @Bean
    SecurityFilterChain myCardsTestSecurity(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/mycards").authenticated()
                        .anyRequest().denyAll())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}
