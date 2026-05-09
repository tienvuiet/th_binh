package com.example.bus_ticket_java_application.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "routes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "departure_location_id", nullable = false)
    private Location departureLocation;

    @ManyToOne
    @JoinColumn(name = "arrival_location_id", nullable = false)
    private Location arrivalLocation;

    @Column(name = "distance_km")
    private BigDecimal distanceKm;
}