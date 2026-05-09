package com.example.bus_ticket_java_application.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "seats", uniqueConstraints = @UniqueConstraint(columnNames = {"trip_id", "seat_number"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(name = "seat_number", nullable = false)
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Enums.SeatStatus status;

    @OneToMany(mappedBy = "seat")
    private List<Ticket> tickets;
    @Transient private String deck;
    @Transient private String seatClass; // available, booked, selected
}