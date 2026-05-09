package com.example.bus_ticket_java_application.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.List;

@Entity
@Table(name = "trips")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(name = "departure_datetime", nullable = false)
    private LocalDateTime departureDatetime;

    @Column(nullable = false)
    private BigDecimal price;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Seat> seats;

    @ManyToMany
    @JoinTable(
            name = "trip_buses",
            joinColumns = @JoinColumn(name = "trip_id"),
            inverseJoinColumns = @JoinColumn(name = "bus_id")
    )

    private Set<Bus> buses;
    public String getDepartureName() {
        return route != null && route.getDepartureLocation() != null
                ? route.getDepartureLocation().getName() : "";
    }

    public String getArrivalName() {
        return route != null && route.getArrivalLocation() != null
                ? route.getArrivalLocation().getName() : "";
    }
    @Transient
    public String getDurationLabel() {
        return "2h";
    }


    // số ghế trống
    @Transient
    private int availableSeats;

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }


    @Transient
    private int selectedSeats;

    public void computeSelectedSeats() {
        if (seats != null) {
            this.selectedSeats = (int) seats.stream()
                    .filter(s -> "selected".equals(s.getSeatClass()))
                    .count();
        }
    }
}