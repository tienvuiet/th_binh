package com.example.bus_ticket_java_application.service.impl;

import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.User;
import com.example.bus_ticket_java_application.repository.UserRepository;
import com.example.bus_ticket_java_application.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Override
    public User register(User user) {
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        user.setRole(Enums.Role.PASSENGER);
        user.setCreatedAt(LocalDateTime.now());
        if (user.getProfile() != null){
            user.getProfile().setUser(user);
        }
        return userRepository.save(user);
    }

    @Override
    public User login(String username, String rawPassword) {
        User user = userRepository.findByUsername(username);
        if (user != null && passwordEncoder.matches(rawPassword, user.getPasswordHash())){
            return user;
        }
        return null;
    }

    @Override
    public User getByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
