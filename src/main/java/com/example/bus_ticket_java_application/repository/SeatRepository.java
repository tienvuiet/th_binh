package com.example.bus_ticket_java_application.repository;

import com.example.bus_ticket_java_application.model.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    // Lấy tất cả ghế theo trip
    List<Seat> findByTripId(Long tripId);
}