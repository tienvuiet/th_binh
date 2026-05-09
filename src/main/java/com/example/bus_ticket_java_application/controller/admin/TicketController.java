package com.example.bus_ticket_java_application.controller.admin;


import com.example.bus_ticket_java_application.model.entity.Ticket;
import com.example.bus_ticket_java_application.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/ticket")
public class TicketController {
    private final TicketService ticketService;
    @GetMapping("/list")
    public String list(
            @PageableDefault(page = 0, size = 6, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(name = "keyword", defaultValue = "", required = false) String keyword,
            Model model
    ){
        Page<Ticket> tickets = ticketService.findAll(keyword, pageable);
        int pageSize = tickets.getSize();
        int totalPage = tickets.getTotalPages();
        int current = tickets.getNumber();
        List<Ticket> list = tickets.getContent();
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("current", current);
        model.addAttribute("keyword", keyword);
        model.addAttribute("tickets", list);
        return "admin/tiket/list";
    }

    @PostMapping("/{id}/approve")
    public String approveTicket(
            @PathVariable("id") Long id,
            @RequestParam(name = "keyword", defaultValue = "", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            RedirectAttributes redirectAttributes
    ) {
        try {
            ticketService.approveTicket(id);
            redirectAttributes.addFlashAttribute("success", "Duyệt vé thành công");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        redirectAttributes.addAttribute("keyword", keyword);
        redirectAttributes.addAttribute("page", page);

        return "redirect:/admin/ticket/list";
    }

    @PostMapping("/{id}/cancel")
    public String cancelTicket(
            @PathVariable("id") Long id,
            @RequestParam(name = "keyword", defaultValue = "", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            RedirectAttributes redirectAttributes
    ) {
        try {
            ticketService.cancelTicket(id);
            redirectAttributes.addFlashAttribute("success", "Hủy vé thành công");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        redirectAttributes.addAttribute("keyword", keyword);
        redirectAttributes.addAttribute("page", page);

        return "redirect:/admin/ticket/list";
    }

}
