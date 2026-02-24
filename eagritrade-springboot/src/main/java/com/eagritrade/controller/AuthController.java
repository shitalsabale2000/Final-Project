package com.eagritrade.controller;

import com.eagritrade.dto.*;
import com.eagritrade.model.EmailOtp;
import com.eagritrade.model.User;
import com.eagritrade.repository.EmailOtpRepository;
import com.eagritrade.repository.UserRepository;
import com.eagritrade.security.JwtTokenProvider;
import com.eagritrade.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/Auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AuthController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EmailOtpRepository emailOtpRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private EmailService emailService;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "User with this email already exists"));
        }
        
        if (!dto.getRole().equals("Farmer") && !dto.getRole().equals("Buyer") && !dto.getRole().equals("Admin")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid role. Must be Farmer, Buyer, or Admin"));
        }
        
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());
        user.setIsActive(true);
        
        user = userRepository.save(user);
        
        String token = tokenProvider.generateToken(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
        
        return ResponseEntity.ok(new AuthResponseDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token
        ));
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDto dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElse(null);
        
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid email or password"));
        }
        
        if (!user.isActive()) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Account is deactivated"));
        }
        
        String token = tokenProvider.generateToken(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
        
        return ResponseEntity.ok(new AuthResponseDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token
        ));
    }
    
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpDto dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElse(null);
        
        if (user == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "User with this email does not exist"));
        }
        
        if (!user.isActive()) {
            return ResponseEntity.status(400)
                    .body(Map.of("message", "Your account is deactivated"));
        }
        
        // Generate 6-digit OTP
        String otpCode = String.format("%06d", new Random().nextInt(999999));
        
        // Delete existing unused OTPs
        emailOtpRepository.findByEmailAndIsUsedFalse(dto.getEmail())
                .forEach(emailOtpRepository::delete);
        
        // Save new OTP
        EmailOtp otp = new EmailOtp();
        otp.setEmail(dto.getEmail());
        otp.setOtpCode(otpCode);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otp.setPurpose("Login");
        emailOtpRepository.save(otp);
        
        // Send email
        try {
            emailService.sendOtpEmail(dto.getEmail(), otpCode, user.getName());
            return ResponseEntity.ok(Map.of("message", "OTP sent successfully to your email"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Failed to send OTP email", "error", e.getMessage()));
        }
    }
    
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpDto dto) {
        EmailOtp otp = emailOtpRepository
                .findTopByEmailAndOtpCodeAndIsUsedFalseOrderByCreatedAtDesc(dto.getEmail(), dto.getOtpCode())
                .orElse(null);
        
        if (otp == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid OTP"));
        }
        
        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "OTP has expired. Please request a new one"));
        }
        
        User user = userRepository.findByEmail(dto.getEmail())
                .orElse(null);
        
        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid password"));
        }
        
        if (!user.isActive()) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Your account is deactivated"));
        }
        
        // Mark OTP as used
        otp.setIsUsed(true);
        otp.setUsedAt(LocalDateTime.now());
        emailOtpRepository.save(otp);
        
        String token = tokenProvider.generateToken(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
        
        return ResponseEntity.ok(new AuthResponseDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token
        ));
    }
}
