package com.example.bus_ticket_java_application.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {

    @Id
    private Long userId; // PK + FK liên kết User

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
    private String fullName;
    private String phone;
    private String email;
    private String address;
}