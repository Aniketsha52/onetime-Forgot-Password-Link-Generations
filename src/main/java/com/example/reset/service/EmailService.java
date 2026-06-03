package com.example.reset.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmailService {


    private String buildEmailBody(String resetLink) {
        return """
                Hello,

                You requested a password reset. Click the link below to set a new password.
                This link expires in 15 minutes and can only be used once.

                %s

                If you did not request this, please ignore this email.
                Your password will remain unchanged.

                — The Support Team
                """.formatted(resetLink);
    }
}
