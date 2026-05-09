package com.example.bus_ticket_java_application.controller.admin;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class AdminController {

    @GetMapping("/admin")
    public String dashboard(HttpSession session, Model model) {
        Object role = session.getAttribute("role");
        if (role == null || !"ADMIN".equals(role.toString())) {
            // không phải admin → quay lại login
            return "redirect:/auth/login";
        }

        return "admin/dashboard"; // phải có file src/main/resources/templates/admin/dashboard.html
    }
}