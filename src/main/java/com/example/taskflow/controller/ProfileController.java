package com.example.taskflow.controller;


import java.util.HashMap;
import java.util.Map;
import com.example.taskflow.model.User;
import com.example.taskflow.service.TaskService;
import com.example.taskflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Hiển thị trang cá nhân
    @GetMapping
    public String showProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        // Thông tin cá nhân
        model.addAttribute("user", user);

        // Thống kê cá nhân
        long totalTasks = taskService.getTotalTasksCount(user);
        long completedTasks = taskService.getCompletedTasksCount(user);
        long pendingTasks = taskService.getPendingTasksCount(user);
        double completionRate = totalTasks > 0 ? (completedTasks * 100.0 / totalTasks) : 0;

        model.addAttribute("totalTasks", totalTasks);
        model.addAttribute("completedTasks", completedTasks);
        model.addAttribute("pendingTasks", pendingTasks);
        model.addAttribute("completionRate", Math.round(completionRate));

        // Streak (số ngày liên tục hoàn thành task)
        int streak = calculateStreak(user);
        model.addAttribute("streak", streak);

        // Badge
        model.addAttribute("badges", getBadges(user, totalTasks, completedTasks, streak));

        return "profile";
    }

    // Cập nhật thông tin cá nhân
    @PostMapping("/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String fullName,
                                @RequestParam String email,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
            user.setFullName(fullName);
            user.setEmail(email);
            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("success", "Cập nhật thông tin thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    // Đổi mật khẩu
    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        // Kiểm tra mật khẩu hiện tại
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            redirectAttributes.addFlashAttribute("passwordError", "Mật khẩu hiện tại không đúng!");
            return "redirect:/profile";
        }

        // Kiểm tra mật khẩu mới và xác nhận
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("passwordError", "Mật khẩu mới và xác nhận không khớp!");
            return "redirect:/profile";
        }

        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("passwordError", "Mật khẩu mới phải có ít nhất 6 ký tự!");
            return "redirect:/profile";
        }

        // Cập nhật mật khẩu
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.updateUser(user);
        redirectAttributes.addFlashAttribute("success", "Đổi mật khẩu thành công!");

        return "redirect:/profile";
    }

    // Upload avatar
    @PostMapping("/upload-avatar")
    public String uploadAvatar(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam("avatar") MultipartFile file,
                               RedirectAttributes redirectAttributes) {
        try {
            if (file.isEmpty()) {
                redirectAttributes.addFlashAttribute("avatarError", "Vui lòng chọn file ảnh!");
                return "redirect:/profile";
            }

            // Kiểm tra loại file
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                redirectAttributes.addFlashAttribute("avatarError", "Chỉ chấp nhận file ảnh!");
                return "redirect:/profile";
            }

            // Tạo tên file duy nhất
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get("uploads/avatars/");

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);
            Files.write(filePath, file.getBytes());

            // Lưu đường dẫn vào database
            User user = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
            user.setAvatarUrl("/uploads/avatars/" + fileName);
            userService.updateUser(user);

            redirectAttributes.addFlashAttribute("success", "Cập nhật avatar thành công!");

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("avatarError", "Lỗi khi upload ảnh!");
        }
        return "redirect:/profile";
    }

    // Tính streak (số ngày liên tục hoàn thành task)
    private int calculateStreak(User user) {
        // Logic đơn giản: đếm số ngày liên tiếp gần nhất có task hoàn thành
        // Có thể phức tạp hơn tùy nhu cầu
        long completedTasks = taskService.getCompletedTasksCount(user);
        if (completedTasks == 0) return 0;
        // Tạm tính: mỗi 5 task hoàn thành = 1 ngày streak
        return (int) (completedTasks / 5);
    }

    // Lấy danh sách badge
    private java.util.List<Badge> getBadges(User user, long totalTasks, long completedTasks, int streak) {
        java.util.List<Badge> badges = new java.util.ArrayList<>();

        // Badge: Người mới
        if (totalTasks >= 1) {
            badges.add(new Badge("🌱 Người mới", "Đã tạo công việc đầu tiên", "success"));
        }

        // Badge: Chăm chỉ
        if (totalTasks >= 10) {
            badges.add(new Badge("💪 Chăm chỉ", "Đã tạo 10+ công việc", "primary"));
        }

        // Badge: Hoàn thành xuất sắc
        if (completedTasks >= 5) {
            badges.add(new Badge("🏆 Hoàn thành xuất sắc", "Đã hoàn thành 5+ công việc", "warning"));
        }

        // Badge: Master
        if (completedTasks >= 20) {
            badges.add(new Badge("👑 Task Master", "Đã hoàn thành 20+ công việc", "danger"));
        }

        // Badge: Streak
        if (streak >= 7) {
            badges.add(new Badge("🔥 Streak 7+", "Hoàn thành task 7+ ngày liên tiếp", "info"));
        }

        return badges;
    }

    // Inner class cho Badge
    static class Badge {
        String name;
        String description;
        String color;

        Badge(String name, String description, String color) {
            this.name = name;
            this.description = description;
            this.color = color;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getColor() { return color; }
    }

    // API lấy thông tin user bao gồm avatar
    @GetMapping("/api/user-info")
    @ResponseBody
    public Map<String, Object> getUserInfo(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        Map<String, Object> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() :
                "https://ui-avatars.com/api/?background=0d6efd&color=fff&name=" + user.getFullName());

        return response;
    }
}