
package com.agri.marketplace.controller;

import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.agri.marketplace.dto.request.RegisterRequest;
import com.agri.marketplace.dto.response.RegisterResponse;
import com.agri.marketplace.entity.User;
import com.agri.marketplace.exception.InvalidCredentialsException;
import com.agri.marketplace.service.UserService;

import com.agri.marketplace.dto.request.LoginRequest;
import com.agri.marketplace.dto.response.LoginResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Injecting the UserService to handle user registration and login
    private final UserService userService;

    // Constructor for AuthController to initialize UserService
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Endpoint for user registration
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        User user = userService.registerUser(request);

        RegisterResponse response = new RegisterResponse(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Endpoint for user login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        String token = userService.loginUser(request);

        User user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

        LoginResponse response = new LoginResponse(token, user);

        return ResponseEntity.ok(response);
    }

}
