package com.example.bus_ticket_java_application.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private Enums.PaymentMethod paymentMethod; // ENUM('CASH','VNPay','MoMo')

    @Column(name = "payment_datetime")
    private LocalDateTime paymentDatetime;

    @Enumerated(EnumType.STRING)
    private Enums.PaymentStatus status;
}