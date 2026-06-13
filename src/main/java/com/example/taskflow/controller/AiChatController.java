package com.example.taskflow.controller;

import com.example.taskflow.model.User;
import com.example.taskflow.service.AiChatService;
import com.example.taskflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private UserService userService;

    @PostMapping
    public Map<String, String> chat(@AuthenticationPrincipal UserDetails userDetails,
                                    @RequestBody Map<String, String> body) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        String message = body.get("message");
        String reply = aiChatService.chat(user, message);
        return Map.of("reply", reply);
    }
}
