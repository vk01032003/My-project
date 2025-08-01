package com.fdy.client_portal.config;

import com.fdy.client_portal.auth.JwtAuthFilter;
import com.fdy.client_portal.service.JwtService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.*;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.*;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtFilter) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/login").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .authenticationProvider(authProvider())
                .build();
    }

    @Bean
    public AuthenticationProvider authProvider() {
        return new DaoAuthenticationProvider() {{
            setUserDetailsService(username -> {
                // In real app, fetch from DB
                if ("admin".equals(username)) {
                    return User.withUsername("admin")
                            .password("{noop}admin") // {noop} = no password encoder
                            .roles("USER")
                            .build();
                }
                throw new UsernameNotFoundException("User not found");
            });
        }};
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public JwtAuthFilter jwtFilter(JwtService jwtService) {
        return new JwtAuthFilter(jwtService);
    }
}