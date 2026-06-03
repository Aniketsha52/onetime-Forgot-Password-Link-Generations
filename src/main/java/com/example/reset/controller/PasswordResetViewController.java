package com.example.reset.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PasswordResetViewController {

        @GetMapping("/reset-password")
        public String resetPasswordPage(@RequestParam String token, Model model) {
            model.addAttribute("token", token);
            return "reset-password.html"; // resolves to src/main/resources/templates/reset-password.html
        }
}
