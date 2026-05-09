package com.example.bus_ticket_java_application.service;

import com.example.bus_ticket_java_application.model.entity.User;

public interface UserService {
    User register(User user);
    User login(String username, String rawPassword);
    User getByUsername(String username);

}