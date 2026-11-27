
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

    @PostMapping("/register")
    public Map<String, String> register(@RequestBody User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            return Map.of("message", "Email already registered");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        return Map.of("message", "Registration successful");
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody User loginUser) {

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
