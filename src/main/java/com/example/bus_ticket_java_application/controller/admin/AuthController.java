package com.example.bus_ticket_java_application.controller.admin;


import com.example.bus_ticket_java_application.model.dto.RegisterDTO;
import com.example.bus_ticket_java_application.model.dto.UserDTO;
import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.model.entity.User;
import com.example.bus_ticket_java_application.model.entity.UserProfile;
import com.example.bus_ticket_java_application.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
   private final UserService userService;
    @GetMapping("/login")
    public String loginForm(Model model, HttpSession session){
        Object role = session.getAttribute("role");
        if ("ADMIN".equals(role)) {
            return "redirect:/admin";
        }
        if (role != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("user", new UserDTO());
        return "admin/auth/login";
    }


    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute("user") UserDTO userDTO,
            BindingResult result,
            HttpServletRequest request,
            Model model
    ) {
        if (result.hasErrors()) {
            return "admin/auth/login";
        }

        // Xóa session cũ để tránh giữ userId sai
        request.getSession().invalidate();
        HttpSession session = request.getSession(true);

        // Admin cứng
        if ("sacanana".equals(userDTO.getUsername()) &&
                "151906".equals(userDTO.getPassword())) {

            session.setAttribute("userLogin", "sacanana");
            session.setAttribute("role", "ADMIN");
            session.removeAttribute("userId");

            return "redirect:/admin";
        }

        User user = userService.login(userDTO.getUsername(), userDTO.getPassword());

        if (user != null) {
            session.setAttribute("userLogin", user.getUsername());
            session.setAttribute("role", user.getRole().name());
            session.setAttribute("userId", user.getId());

            System.out.println("LOGIN username = " + user.getUsername());
            System.out.println("LOGIN userId = " + user.getId());
            System.out.println("LOGIN role = " + user.getRole());

            if (user.getRole() == Enums.Role.PASSENGER) {
                return "redirect:/home";
            } else if (user.getRole() == Enums.Role.STAFF) {
                return "redirect:/dashboard";
            } else if (user.getRole() == Enums.Role.ADMIN) {
                return "redirect:/admin";
            }
        }

        model.addAttribute("error", "Tài khoản hoặc mật khẩu không chính xác!");
        return "admin/auth/login";
    }


   @GetMapping("/register")
    public String registerForm(
            Model model
   ){
        model.addAttribute("user", new RegisterDTO());
        return "admin/auth/register";
   }


   @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("user") RegisterDTO registerDTO,
            BindingResult result,
            Model model
   ){
       if (result.hasErrors()){
           return "admin/auth/register";
       }
       if (userService.getByUsername(registerDTO.getUsername()) != null){
           model.addAttribute("error", "Username đã tồn tại");
           return "admin/auth/register";
       }
       if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())){
           model.addAttribute("error", "Mật khẩu và mật khẩu xác nhận không khớp!");
           return "admin/auth/register";
       }
       User user = User.builder()
               .username(registerDTO.getUsername())
               .passwordHash(registerDTO.getPassword())
               .role(Enums.Role.PASSENGER)
               .build();
       UserProfile profile = UserProfile.builder()
               .user(user)
               .fullName(registerDTO.getFullName())
               .email(registerDTO.getEmail())
               .phone(registerDTO.getPhone())
               .address(registerDTO.getAddress())
               .build();
       user.setProfile(profile);
       userService.register(user);
       return "redirect:/auth/login";
   }

   @GetMapping("/logout")
    public String logout(HttpSession session){
       session.invalidate();
       return "redirect:/auth/login";
   }
}
