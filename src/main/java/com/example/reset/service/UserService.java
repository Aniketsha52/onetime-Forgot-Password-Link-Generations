package com.example.reset.service;

import com.example.reset.entity.PasswordResetToken;
import com.example.reset.entity.User;
import com.example.reset.repository.PasswordResetTokenRepository;
import com.example.reset.repository.RefreshTokenRepository;
import com.example.reset.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private static final int TOKEN_EXPIRY_MINUTES = 15;

    @Value("${app.base-url}")
    private String baseUrl;  // e.g. https://yourapp.com

    @Autowired
    private UserRepository userRepository;
    @Autowired private PasswordResetTokenRepository tokenRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EmailService emailService;
    @Autowired private RefreshTokenRepository refreshTokenRepository;

    public void initiatePasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Remove any existing reset token for this user
        tokenRepository.deleteByUser(user);

        // Generate a cryptographically secure token
        String rawToken = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(rawToken);
        resetToken.setUser(user);
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_MINUTES));
        resetToken.setUsed(false);
        tokenRepository.save(resetToken);

        // Build the full clickable reset link
        String resetLink = baseUrl + "/reset-password?token=" + rawToken;

        // Send it
        System.out.println("Sending reset link to " + resetLink);
    }

    public void resetPassword(String rawToken, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(rawToken)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (resetToken.isUsed()) {
            throw new RuntimeException("Token has already been used");
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token has expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Mark token as used — one-time only
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        // Invalidate all active sessions — force re-login after reset
        refreshTokenRepository.deleteByUser(user);
    }
}
