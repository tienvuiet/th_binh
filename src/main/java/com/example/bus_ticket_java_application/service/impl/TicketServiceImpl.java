package com.example.bus_ticket_java_application.service.impl;

import com.example.bus_ticket_java_application.model.dto.TicketLookupView;
import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.Seat;
import com.example.bus_ticket_java_application.model.entity.Ticket;
import com.example.bus_ticket_java_application.model.entity.Trip;
import com.example.bus_ticket_java_application.model.entity.User;
import com.example.bus_ticket_java_application.repository.SeatRepository;
import com.example.bus_ticket_java_application.repository.TicketRepository;
import com.example.bus_ticket_java_application.repository.TripRepository;
import com.example.bus_ticket_java_application.repository.UserRepository;
import com.example.bus_ticket_java_application.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final SeatRepository   seatRepository;
    private final TripRepository   tripRepository;
    private final UserRepository   userRepository;

    // ─────────────────────────────────────────────────────────────────────────
    // Lấy vé theo codes
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public List<Ticket> getTicketsByCodes(List<String> ticketCodes) {
        return ticketRepository.findAllByTicketCodeIn(ticketCodes);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Đặt ghế — tạo ticket PENDING + ghế PENDING
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public List<Ticket> bookSeats(Long tripId, Long userId, List<Long> seatIds,
                                  String fullName, String phone, String email) {

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Seat> seats = seatRepository.findAllById(seatIds);
        List<Ticket> tickets = new ArrayList<>();

        for (Seat seat : seats) {
            if (seat.getStatus() != Enums.SeatStatus.AVAILABLE) {
                throw new RuntimeException("Ghế " + seat.getSeatNumber() + " đã được đặt");
            }

            seat.setStatus(Enums.SeatStatus.PENDING);
            seatRepository.save(seat);

            Ticket ticket = new Ticket();
            ticket.setTicketCode("TCK" + System.currentTimeMillis());
            ticket.setTrip(trip);
            ticket.setUser(user);
            ticket.setSeat(seat);
            ticket.setFullName(fullName);
            ticket.setPhone(phone);
            ticket.setEmail(email);
            ticket.setTotalPrice(trip.getPrice());
            ticket.setStatus(Enums.TicketStatus.PENDING);

            tickets.add(ticketRepository.save(ticket));
        }

        return tickets;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Xác nhận thanh toán — ticket PENDING → PAID, ghế PENDING → BOOKED
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public void confirmPayment(List<String> ticketCodes,
                               Enums.PaymentMethod paymentMethod) {

        List<Ticket> tickets = ticketRepository.findAllByTicketCodeIn(ticketCodes);

        if (tickets.isEmpty()) {
            throw new RuntimeException("Không tìm thấy vé để xác nhận thanh toán");
        }

        for (Ticket ticket : tickets) {
            ticket.setStatus(Enums.TicketStatus.PAID);
            ticketRepository.save(ticket);

            Seat seat = ticket.getSeat();
            if (seat != null) {
                seat.setStatus(Enums.SeatStatus.BOOKED);
                seatRepository.save(seat);
            }
        }
    }



    // loc sdt ma ve
    public Optional<TicketLookupView> lookupTicketByUserId(
            String ticketCode,
            String phone,
            Long userId
    ) {
        return ticketRepository.lookupTicketByUserId(ticketCode, phone, userId);
    }



    // tim kiem theo ten va hien thi toan bo tiket

    @Override
    public Page<Ticket> findAll(String fullName, Pageable pageable) {
        return ticketRepository.findByFullNameContainingIgnoreCase(fullName, pageable);
    }


    // duyệt và hủy vé

    @Override
    @Transactional
    public void approveTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vé"));

        if (ticket.getStatus() == Enums.TicketStatus.CANCELLED) {
            throw new RuntimeException("Vé đã bị hủy, không thể duyệt");
        }

        if (ticket.getStatus() == Enums.TicketStatus.PAID) {
            throw new RuntimeException("Vé đã được duyệt trước đó");
        }

        if (ticket.getStatus() != Enums.TicketStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể duyệt vé đang chờ thanh toán");
        }

        Seat seat = ticket.getSeat();

        if (seat == null) {
            throw new RuntimeException("Vé không có ghế liên kết");
        }

        ticket.setStatus(Enums.TicketStatus.PAID);
        seat.setStatus(Enums.SeatStatus.BOOKED);

        seatRepository.save(seat);
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vé"));

        if (ticket.getStatus() == Enums.TicketStatus.CANCELLED) {
            throw new RuntimeException("Vé đã bị hủy trước đó");
        }

        Seat seat = ticket.getSeat();

        ticket.setStatus(Enums.TicketStatus.CANCELLED);

        if (seat != null) {
            seat.setStatus(Enums.SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }

        ticketRepository.save(ticket);
    }

    @Override
    public List<TicketLookupView> findTicketViewsByUserId(Long userId) {
        return ticketRepository.findTicketViewsByUserId(userId);
    }




    // hủy vé
    @Override
    @Transactional
    public void cancelTicketUser(String ticketCode) {
        Ticket ticket = ticketRepository
                .findByTicketCodeForUpdate(ticketCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vé"));

        if (ticket.getStatus() == Enums.TicketStatus.CANCELLED) {
            throw new RuntimeException("Vé này đã được hủy trước đó");
        }

        if (ticket.getStatus() == Enums.TicketStatus.PAID) {
            throw new RuntimeException("Vé đã thanh toán, vui lòng liên hệ nhân viên để được hỗ trợ hủy vé");
        }

        ticket.setStatus(Enums.TicketStatus.CANCELLED);

        Seat seat = ticket.getSeat();
        if (seat != null) {
            seat.setStatus(Enums.SeatStatus.AVAILABLE);
        }

        ticketRepository.save(ticket);
    }
}