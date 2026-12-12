
package com.agri.marketplace.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.agri.marketplace.dto.request.RegisterRequest;
import com.agri.marketplace.dto.request.LoginRequest;
import com.agri.marketplace.dto.response.RegisterResponse;
import com.agri.marketplace.dto.response.LoginResponse;
import com.agri.marketplace.entity.User;
import com.agri.marketplace.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // User registration
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        User user = userService.registerUser(request);

        RegisterResponse response = new RegisterResponse(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // User login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        String token = userService.loginUser(request);

        User user = userService.findByEmail(request.getEmail())
                .orElseThrow();

        LoginResponse response = new LoginResponse(token, user);

        return ResponseEntity.ok(response);
    }

    // Get currently authenticated user
    @GetMapping("/me")
    public ResponseEntity<RegisterResponse> getLoggedInUser(
            Authentication authentication) {

        String email = authentication.getName();

        User user = userService.findByEmail(email)
                .orElseThrow();

        RegisterResponse response = new RegisterResponse(user);

        return ResponseEntity.ok(response);
    }
}
