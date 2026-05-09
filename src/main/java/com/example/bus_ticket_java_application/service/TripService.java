package com.example.bus_ticket_java_application.service;

import com.example.bus_ticket_java_application.model.entity.Trip;

import java.util.List;

public interface TripService {
    Trip findbyId(Long id);
}
