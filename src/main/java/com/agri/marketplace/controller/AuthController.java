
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
import com.agri.marketplace.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        User user = userService.registerUser(request);

        RegisterResponse response = new RegisterResponse(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
