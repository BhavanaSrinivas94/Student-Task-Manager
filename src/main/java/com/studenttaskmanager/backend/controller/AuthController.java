package com.studenttaskmanager.backend.controller;

import com.studenttaskmanager.backend.model.User;
import com.studenttaskmanager.backend.repository.UserRepository;
import com.studenttaskmanager.backend.service.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // REGISTER
    @PostMapping("/register")
    public Map<String, String> register(@RequestBody User user) {

        if (user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {

            return Map.of("message", "Email and password are required");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            return Map.of("message", "Email already registered");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        System.out.println("Registering email: " + user.getEmail());
        System.out.println("Password received: " + (user.getPassword() != null));

        return Map.of("message", "Registration successful");
    }

    // LOGIN
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody User loginUser) {

        if (loginUser.getEmail() == null || loginUser.getEmail().isBlank()
                || loginUser.getPassword() == null || loginUser.getPassword().isBlank()) {

            return Map.of("message", "Email and password are required");
        }

        User user = userRepository.findByEmail(loginUser.getEmail())
                .orElse(null);

        if (user == null ||
                !passwordEncoder.matches(
                        loginUser.getPassword(),
                        user.getPassword())) {

            return Map.of("message", "Invalid email or password");
        }

        String token = jwtService.generateToken(user);

        return Map.of(
                "message", "Login successful",
                "email", user.getEmail(),
                "token", token
        );
    }
}