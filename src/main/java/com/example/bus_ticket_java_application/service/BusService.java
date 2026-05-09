package com.example.bus_ticket_java_application.service;

import com.example.bus_ticket_java_application.model.entity.Bus;
import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.Location;
import com.example.bus_ticket_java_application.model.entity.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface BusService {
    Page<Bus> findAll(Pageable pageable, String keyword, Enums.BusType  type);
    Bus findById(Long id);
    void save(Bus bus);
    void delete(Long id);
    boolean existsByLicensePlate(String licensePlate);


    //home

    List<Location> getAllLocations();


    List<Trip> searchTripsByRoute(Long fromId, Long toId);
    List<Object> getPopularRoutes();
}
