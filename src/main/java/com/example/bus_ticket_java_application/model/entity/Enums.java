package com.example.bus_ticket_java_application.model.entity;

public class Enums {
    public enum Role { PASSENGER, STAFF, ADMIN }
    public enum BusType { LIMOUSINE, SLEEPER, SEAT, VIP }
    public enum SeatStatus { AVAILABLE, PENDING, BOOKED }
    public enum TicketStatus { PENDING, PAID, CANCELLED }
    public enum PaymentMethod { CASH, VNPay, MoMo }
    public enum PaymentStatus { PENDING, SUCCESS, FAILED }
}
