package com.example.bus_ticket_java_application.service;

import com.example.bus_ticket_java_application.model.dto.TicketLookupView;
import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketService {

    List<Ticket> getTicketsByCodes(List<String> ticketCodes);

    List<Ticket> bookSeats(Long tripId, Long userId, List<Long> seatIds,
                           String fullName, String phone, String email);

    // Bỏ discountAmount, đổi paymentMethod sang enum
    void confirmPayment(List<String> ticketCodes, Enums.PaymentMethod paymentMethod);
    Optional<TicketLookupView> lookupTicketByUserId(
            String ticketCode,
            String phone,
            Long userId
    );


    Page<Ticket> findAll(String fullName, Pageable pageable);


    void approveTicket(Long ticketId);

    void cancelTicket(Long ticketId);
    void cancelTicketUser(String ticketCode);
    List<TicketLookupView> findTicketViewsByUserId( Long userId);
}