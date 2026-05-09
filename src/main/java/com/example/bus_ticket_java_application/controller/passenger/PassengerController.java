package com.example.bus_ticket_java_application.controller.passenger;

import com.example.bus_ticket_java_application.model.dto.TicketLookupView;
import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.Seat;
import com.example.bus_ticket_java_application.model.entity.Ticket;
import com.example.bus_ticket_java_application.model.entity.Trip;
import com.example.bus_ticket_java_application.service.BusService;
import com.example.bus_ticket_java_application.service.TripService;
import com.example.bus_ticket_java_application.service.TicketService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequiredArgsConstructor
public class PassengerController {

    private final BusService busService;
    private final TripService tripService;
    private final TicketService ticketService;
    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }
    // ─────────────────────────────────────────────────────────────────────────
    // GET /home  —  Trang tìm kiếm chuyến xe
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/home")
    public String home(
            Model model,
            HttpSession session,
            @RequestParam(required = false) Long fromId,
            @RequestParam(required = false) Long toId) {

        Object username = session.getAttribute("userLogin");
        model.addAttribute("username", username);

        model.addAttribute("locations",     busService.getAllLocations());
        model.addAttribute("popularRoutes", busService.getPopularRoutes());

        List<Trip> trips = Collections.emptyList();
        if (fromId != null && toId != null) {
            trips = busService.searchTripsByRoute(fromId, toId);

            for (Trip trip : trips) {
                int available = 0;
                for (Seat seat : trip.getSeats()) {
                    if (seat.getStatus() == Enums.SeatStatus.BOOKED) {
                        seat.setSeatClass("booked");
                    } else if (seat.getStatus() == Enums.SeatStatus.PENDING) {
                        seat.setSeatClass("pending");
                    } else {
                        seat.setSeatClass("available");
                    }

                    int index = trip.getSeats().indexOf(seat) + 1;
                    seat.setDeck(index <= 15 ? "lower" : "upper");

                    if (seat.getStatus() == Enums.SeatStatus.AVAILABLE) {
                        available++;
                    }
                }
                trip.setAvailableSeats(available);
                trip.computeSelectedSeats();
            }

            if (!trips.isEmpty()) {
                model.addAttribute("fromName", trips.get(0).getRoute().getDepartureLocation().getName());
                model.addAttribute("toName",   trips.get(0).getRoute().getArrivalLocation().getName());
            }
        }

        model.addAttribute("trips", trips);
        return "passenger/home";
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /logout
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/home";
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /passenger/select-seats/{tripId}  —  Trang chọn ghế
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/passenger/select-seats/{tripId}")
    public String selectSeats(
            @PathVariable Long tripId,
            Model model,
            HttpSession session) {

        Trip trip = tripService.findbyId(tripId);

        Object username = session.getAttribute("userLogin");
        model.addAttribute("username", username);

        List<Seat> seats = trip.getSeats();
        if (seats == null) {
            seats = new ArrayList<>();
        }

        int lowerTotal = 15;
        int upperTotal = 14;
        int totalSeats = lowerTotal + upperTotal;

        Map<Integer, Seat> seatMap = new HashMap<>();

        for (Seat seat : seats) {
            int seatOrder = extractSeatOrder(seat.getSeatNumber());
            if (seatOrder > 0) {
                seatMap.put(seatOrder, seat);
            }
        }

        List<Seat> completedSeats = new ArrayList<>();

        for (int i = 1; i <= totalSeats; i++) {
            Seat seat = seatMap.get(i);

            if (seat == null) {
                seat = new Seat();
                seat.setId((long) -i);
                seat.setSeatNumber("S" + i);
                seat.setStatus(Enums.SeatStatus.AVAILABLE);
            }

            seat.setDeck(i <= lowerTotal ? "lower" : "upper");

            if (seat.getStatus() == Enums.SeatStatus.BOOKED) {
                seat.setSeatClass("booked");
            } else if (seat.getStatus() == Enums.SeatStatus.PENDING) {
                seat.setSeatClass("pending");
            } else {
                seat.setSeatClass("available");
            }

            completedSeats.add(seat);
        }

        List<Seat> lowerLeftSeats = new ArrayList<>();
        List<Seat> lowerRightSeats = new ArrayList<>();
        List<Seat> upperLeftSeats = new ArrayList<>();
        List<Seat> upperRightSeats = new ArrayList<>();

        for (Seat seat : completedSeats) {
            int order = extractSeatOrder(seat.getSeatNumber());

            if ("lower".equals(seat.getDeck())) {
                if (order % 2 != 0) {
                    lowerLeftSeats.add(seat);
                } else {
                    lowerRightSeats.add(seat);
                }
            } else {
                if (order % 2 != 0) {
                    upperLeftSeats.add(seat);
                } else {
                    upperRightSeats.add(seat);
                }
            }
        }

        trip.setSeats(completedSeats);

        model.addAttribute("trip", trip);
        model.addAttribute("tripId", trip.getId());
        model.addAttribute("tripPrice", trip.getPrice());

        model.addAttribute("lowerLeftSeats", lowerLeftSeats);
        model.addAttribute("lowerRightSeats", lowerRightSeats);
        model.addAttribute("upperLeftSeats", upperLeftSeats);
        model.addAttribute("upperRightSeats", upperRightSeats);

        return "fragments/seat-layout";
    }

    private int extractSeatOrder(String seatNumber) {
        if (seatNumber == null || seatNumber.isBlank()) {
            return -1;
        }

        String digits = seatNumber.replaceAll("\\D+", "");

        if (digits.isBlank()) {
            return -1;
        }

        return Integer.parseInt(digits);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /passenger/book  —  Đặt ghế, trả về JSON + redirectUrl
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/passenger/book")
    @ResponseBody
    public ResponseEntity<?> bookSeats(
            @RequestParam Long tripId,
            @RequestParam List<Long> seatIds,
            @RequestParam String fullName,
            @RequestParam String phone,
            @RequestParam String email,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Bạn cần đăng nhập để đặt vé"));
        }

        try {
            List<Ticket> tickets = ticketService.bookSeats(
                    tripId, userId, seatIds, fullName, phone, email);

            List<String> ticketCodes = tickets.stream()
                    .map(Ticket::getTicketCode)
                    .toList();

            // Tạo redirect URL dạng: /passenger/payment?tickets=TCK1,TCK2
            String redirectUrl = "/passenger/payment?tickets="
                    + String.join(",", ticketCodes);

            return ResponseEntity.ok(Map.of(
                    "success",     true,
                    "ticketCodes", ticketCodes,
                    "redirectUrl", redirectUrl   // Front-end dùng để chuyển trang
            ));

        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", ex.getMessage()));
        }
    }



    // loc sdt ma code ve
    @GetMapping("/passenger/tickets")
    public String lookupTicketPage(
            @RequestParam(required = false) String ticketCode,
            @RequestParam(required = false) String phone,
            Model model,
            HttpSession session) {

        Object username = session.getAttribute("userLogin");
        Long userId = (Long) session.getAttribute("userId");

        model.addAttribute("username", username);
        model.addAttribute("ticketCode", ticketCode);
        model.addAttribute("phone", phone);

        // Chặn chưa đăng nhập
        if (userId == null) {
            model.addAttribute("searched", false);
            model.addAttribute("tickets", Collections.emptyList());
            model.addAttribute("errorMsg", "Bạn cần đăng nhập để tra cứu vé");
            return "passenger/ticket-lookup";
            // Hoặc dùng:
            // return "redirect:/auth/login";
        }

        boolean searched =
                (ticketCode != null && !ticketCode.trim().isEmpty())
                        || (phone != null && !phone.trim().isEmpty());

        model.addAttribute("searched", searched);

        List<TicketLookupView> tickets = Collections.emptyList();

        if (searched) {
            try {
                if (ticketCode == null || ticketCode.trim().isEmpty()
                        || phone == null || phone.trim().isEmpty()) {

                    model.addAttribute("errorMsg", "Vui lòng nhập đầy đủ mã vé và số điện thoại");

                } else {
                    Optional<TicketLookupView> ticket =
                            ticketService.lookupTicketByUserId(
                                    ticketCode.trim(),
                                    phone.trim(),
                                    userId
                            );

                    if (ticket.isPresent()) {
                        tickets = List.of(ticket.get());
                    } else {
                        model.addAttribute("errorMsg", "Không tìm thấy vé thuộc tài khoản của bạn");
                    }
                }

            } catch (RuntimeException ex) {
                model.addAttribute("errorMsg", ex.getMessage());
            }

        } else {
            tickets = ticketService.findTicketViewsByUserId(userId);
        }
        System.out.println(tickets);
        model.addAttribute("tickets", tickets);

        return "passenger/ticket-lookup";
    }





    //hủy vé
    @PostMapping("/passenger/tickets/{ticketCode}/cancel")
    @ResponseBody
    public ResponseEntity<?> cancelTicket(
            @PathVariable String ticketCode
    ) {
        try {
            ticketService.cancelTicketUser(ticketCode);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Hủy vé thành công"
            ));

        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "success", false,
                            "message", ex.getMessage()
                    ));
        }
    }
}