package com.florelle.config;

import com.florelle.repository.PlayerRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.http.HttpStatus;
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

                // The title screen and everything it needs is public
                .requestMatchers(
                        "/",
                        "/index.html",
                        "/css/**",
                        "/js/**",
                        "/fonts/**",
                        "/images/**",
                        "/api/auth/register",
                        "/api/auth/csrf",
                        "/error"
                ).permitAll()

                .anyRequest().authenticated()
        );

        // The login form is on the title screen (index.html)
        http.formLogin(form -> form
                .loginPage("/")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/garden.html", true)
                .failureUrl("/?error")
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutSuccessUrl("/?logout")
                .permitAll()
        );

        // API calls without a session get 401 instead of a redirect to the
        // login page, so the JavaScript can handle it.
        http.exceptionHandling(e -> e
                .defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        PathPatternRequestMatcher.withDefaults().matcher("/api/**")
                )
        );

        return http.build();
    }
}