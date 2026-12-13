package com.florelle.config;

import com.florelle.repository.PlayerRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PlayerRepository playerRepository) {

        return username -> playerRepository
                .findByUsername(username)
                .map(player -> User
                        .withUsername(player.getUsername())
                        .password(player.getPasswordHash())
                        .roles("PLAYER")
                        .build())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Player not found"));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth

                .requestMatchers(
                        "/register.html",
                        "/api/auth/register",
                        "/api/auth/csrf",
                        "/error"
                ).permitAll()

                .anyRequest().authenticated()
        );

        http.formLogin(form -> form
                .defaultSuccessUrl("/garden.html", true)
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutSuccessUrl("/login")
                .permitAll()
        );

        return http.build();
    }
}