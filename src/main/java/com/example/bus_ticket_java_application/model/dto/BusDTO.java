package com.example.bus_ticket_java_application.model.dto;


import com.example.bus_ticket_java_application.model.entity.Enums;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BusDTO {
    @NotBlank(message = "Biển số xe không được để trống")
    @Size(min = 3, max = 15, message = "Phải có độ dài từ 3 đến 15 ký tự")
    private String licensePlate;
    @NotNull(message = "Loại xe không được để trống")
    private Enums.BusType type;
    @NotNull(message = "Tổng số ghế thực không được để trống")
    private int totalSeats;

    @NotBlank(message = "Hãng xe không được để trống")
    @Size(min = 3, max = 15, message = "Phải có độ dài từ 3 đến 15 ký tự")
    private String companyName;

    @NotBlank(message = "Tên tài xế xe không được để trống")
    private String driverName;

}
