package com.example.bus_ticket_java_application.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Table(name = "buses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "license_plate", nullable = false, unique = true)
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.BusType type;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "driver_name")
    private String driverName;

    @ManyToMany(mappedBy = "buses")
    private Set<Trip> trips;
    public String getTypeName() {
        return switch (type) {
            case LIMOUSINE -> "Limousine";
            case SLEEPER -> "Giường nằm";
            case SEAT -> "Ghế ngồi";
            case VIP -> "VIP";
        };
    }
}