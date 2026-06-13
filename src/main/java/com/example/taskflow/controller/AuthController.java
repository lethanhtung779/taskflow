package com.example.taskflow.controller;

import com.example.taskflow.model.User;
import com.example.taskflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        System.out.println("=== GET /login ===");
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        System.out.println("=== GET /register ===");
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam String fullName,
                               Model model) {
        System.out.println("=== POST /register ===");
        System.out.println("Username: [" + username + "]");
        System.out.println("Email: [" + email + "]");
        System.out.println("FullName: [" + fullName + "]");
        System.out.println("Password: [" + password + "]");

        try {
            User newUser = userService.registerUser(username, email, password, fullName);
            System.out.println("✅ Đăng ký thành công! User ID: " + newUser.getId());
            return "redirect:/login?registered";
        } catch (Exception e) {
            System.out.println("❌ Lỗi đăng ký: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        System.out.println("=== GET /dashboard ===");
        return "redirect:/tasks";
    }
}