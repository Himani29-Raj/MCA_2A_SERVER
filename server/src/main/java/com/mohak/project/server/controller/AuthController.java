package com.mohak.project.server.controller;

import com.mohak.project.server.dto.LoginRequest;
import com.mohak.project.server.model.User;
import com.mohak.project.server.repository.UserRepository;
import com.mohak.project.server.service.EmailService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.mohak.project.server.service.JwtService;
// import com.mohak.project.server.dto.AuthResponse;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.Optional;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ SIGNUP API (only allow verified users)
    @PostMapping("/signup")
public ResponseEntity<?> signup(@RequestBody User user) {

    if (userRepository.findByEmail(user.getEmail()).isPresent()) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body("Email already exists");
    }

    String otp = String.valueOf((int) (Math.random() * 900000) + 100000);

    user.setOtp(otp);
    user.setVerified(false);

    // encode password
    user.setPassword(passwordEncoder.encode(user.getPassword()));

    userRepository.save(user);

    emailService.sendOtp(user.getEmail(), otp);

    return ResponseEntity.ok("OTP sent to email");
}
    // ✅ LOGIN API (only allow verified users)
   @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {

    Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());

    if (optionalUser.isEmpty()) {
        return ResponseEntity.badRequest().body("User not found");
    }

    User user = optionalUser.get();

    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
        return ResponseEntity.badRequest().body("Invalid password");
    }

    if (!user.isVerified()) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Please verify your email first");
    }

    // ✅ Generate JWT
    String token = jwtService.generateToken(user.getEmail());

    // ✅ Send token + role + name
    Map<String, String> response = new HashMap<>();
    response.put("token", token);
    response.put("role", user.getRole());
    response.put("name", user.getName());

    return ResponseEntity.ok(response);
}
 
    // ✅ user details API
   @GetMapping("/user/me")
public ResponseEntity<?> getCurrentUser(Authentication authentication) {

    String email = authentication.getName();

    User user = userRepository.findByEmail(email).orElseThrow();

    Map<String, String> response = new HashMap<>();
    response.put("name", user.getName());
    response.put("email", user.getEmail());
    response.put("role", user.getRole());

    return ResponseEntity.ok(response);
}
    // ✅ VERIFY OTP API
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String email, @RequestParam String otp) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getOtp() == null || !user.getOtp().equals(otp)) {
            return "Invalid OTP";
        }

        user.setVerified(true);
        user.setOtp(null);
        userRepository.save(user);

        return "Email verified successfully";
    }
}