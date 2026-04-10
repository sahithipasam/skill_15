package com.klu.controller;

import com.klu.dto.*;
import com.klu.entity.User;
import com.klu.repository.UserRepository;
import com.klu.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @PostMapping("/auth/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
    
    	System.out.println("LOGIN API HIT");
        // Authenticate user
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // Fetch user from DB
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate token with actual role
        String token = jwtService.generateToken(user.getUsername(), user.getRole());

        return new AuthResponse(token);
    }
}