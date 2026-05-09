package com.example.bus_ticket_java_application.service.impl;

import com.example.bus_ticket_java_application.model.entity.Trip;
import com.example.bus_ticket_java_application.repository.TripRepository;
import com.example.bus_ticket_java_application.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {
    private final TripRepository tripRepository;

    @Override
    public Trip findbyId(Long id) {
        return tripRepository.findById(id).orElse(null);
    }
}
