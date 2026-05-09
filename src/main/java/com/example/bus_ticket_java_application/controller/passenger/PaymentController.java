package com.example.bus_ticket_java_application.controller.passenger;

import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.Ticket;
import com.example.bus_ticket_java_application.model.entity.Trip;
import com.example.bus_ticket_java_application.service.TicketService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/passenger")
@RequiredArgsConstructor
public class PaymentController {

    private final TicketService ticketService;

    // ─────────────────────────────────────────────────────────────────────────
    // GET /passenger/payment?tickets=TCK1,TCK2,...
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/payment")
    public String payment(
            @RequestParam String tickets,
            HttpSession session,
            Model model) {

        Object username = session.getAttribute("userLogin");
        if (username == null) {
            return "redirect:/auth/login";
        }
        model.addAttribute("username", username);

        List<String> ticketCodes = List.of(tickets.split(","));
        List<Ticket> ticketsList = ticketService.getTicketsByCodes(ticketCodes);

        if (ticketsList.isEmpty()) {
            return "redirect:/home";
        }

        model.addAttribute("tickets", ticketsList);

        Ticket first = ticketsList.get(0);
        Trip trip = first.getTrip();
        model.addAttribute("trip", trip);

        List<String> seatNumbers = ticketsList.stream()
                .map(t -> t.getSeat() != null ? t.getSeat().getSeatNumber() : "?")
                .toList();
        model.addAttribute("seatNumbers", seatNumbers);
        model.addAttribute("seatCount", ticketsList.size());

        BigDecimal pricePerSeat = trip.getPrice();
        BigDecimal totalPrice = pricePerSeat.multiply(BigDecimal.valueOf(ticketsList.size()));
        model.addAttribute("pricePerSeat", pricePerSeat);
        model.addAttribute("totalPrice", totalPrice);

        model.addAttribute("passengerName",  first.getFullName());
        model.addAttribute("passengerPhone", first.getPhone());
        model.addAttribute("passengerEmail", first.getEmail());

        // Danh sách phương thức thanh toán từ enum
        model.addAttribute("paymentMethods", Enums.PaymentMethod.values());

        return "passenger/payment";
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /passenger/confirm-payment
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/confirm-payment")
    public String confirmPayment(
            @RequestParam String paymentMethod,
            @RequestParam List<String> ticketCodes,
            HttpSession session,
            Model model) {

        Object username = session.getAttribute("userLogin");
        if (username == null) {
            return "redirect:/auth/login";
        }

        Enums.PaymentMethod method;
        try {
            method = Enums.PaymentMethod.valueOf(paymentMethod);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "Phương thức thanh toán không hợp lệ");
            return "redirect:/passenger/payment?tickets=" + String.join(",", ticketCodes);
        }

        /*
         * KHÔNG gọi ticketService.confirmPayment() ở đây.
         *
         * Vì confirmPayment() đang chuyển:
         * ticket: PENDING -> PAID
         * seat: PENDING -> BOOKED
         *
         * Passenger chỉ gửi yêu cầu thanh toán.
         * Nhân viên mới là người xác nhận thanh toán.
         */

        List<Ticket> tickets = ticketService.getTicketsByCodes(ticketCodes);

        model.addAttribute("username", username);
        model.addAttribute("ticketCodes", ticketCodes);
        model.addAttribute("tickets", tickets);
        model.addAttribute("paymentMethod", method);
        model.addAttribute("message", "Đặt vé thành công! Vui lòng chờ nhân viên xác nhận.");

        return "passenger/payment-success";
    }
}