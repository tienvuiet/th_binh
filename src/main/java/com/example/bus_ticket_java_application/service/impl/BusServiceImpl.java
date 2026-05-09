package com.example.bus_ticket_java_application.service.impl;

import com.example.bus_ticket_java_application.model.entity.Bus;
import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.Location;
import com.example.bus_ticket_java_application.model.entity.Trip;
import com.example.bus_ticket_java_application.repository.BusRepository;
import com.example.bus_ticket_java_application.service.BusService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BusServiceImpl implements BusService {
    private final BusRepository busRepository;

    @Override
    public Page<Bus> findAll(Pageable pageable, String keyword, Enums.BusType type) {
        keyword = keyword == null ? "" : keyword.trim();
        // type để nguyên null nếu không có filter

        return busRepository.filterBus(keyword, type, pageable);
    }

    @Override
    public Bus findById(Long id) {
        return busRepository.findById(id).orElse(null);
    }

    @Override
    public void save(Bus bus) {
       busRepository.save(bus);
    }

    @Override
    public void delete(Long id) {
       busRepository.deleteById(id);
    }

    @Override
    public boolean existsByLicensePlate(String licensePlate) {
        return busRepository.existsByLicensePlate(licensePlate);
    }



    //home

    @Override
    public List<Location> getAllLocations() {
        // Gọi repository lấy danh sách locations
        return busRepository.findAllLocations();
    }


    @Override
    public List<Object> getPopularRoutes() {
        // Lấy các tuyến phổ biến, có thể dùng query tùy chỉnh
        return busRepository.findPopularRoutes();
    }

    @Override
    public List<Trip> searchTripsByRoute(Long fromId, Long toId) {
        return busRepository.findTripsByRoute(fromId, toId);
    }


}
