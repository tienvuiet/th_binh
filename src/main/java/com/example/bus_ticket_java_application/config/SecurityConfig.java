package com.example.bus_ticket_java_application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // tắt CSRF nếu bạn không dùng token
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll() // tất cả request được phép, controller tự check session
                )
                .formLogin(form -> form.disable()) // tắt form login mặc định
                .logout(logout -> logout.disable()); // tắt logout mặc định

        return http.build();
    }
}