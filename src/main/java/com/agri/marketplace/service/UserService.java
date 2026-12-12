
package com.agri.marketplace.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.agri.marketplace.dto.request.LoginRequest;
import com.agri.marketplace.dto.request.RegisterRequest;
import com.agri.marketplace.entity.User;
import com.agri.marketplace.entity.UserRole;
import com.agri.marketplace.exception.EmailAlreadyExistsException;
import com.agri.marketplace.exception.InvalidCredentialsException;
import com.agri.marketplace.exception.InvalidRegistrationRoleException;
import com.agri.marketplace.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public User registerUser(RegisterRequest request) {

        if (emailExists(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Email is already registered.");
        }

        if (request.getRole() == UserRole.ADMIN) {
            throw new InvalidRegistrationRoleException(
                    "You can only register as a buyer or seller.");
        }

        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        return userRepository.save(user);
    }

    public String loginUser(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid email or password."));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {
            throw new InvalidCredentialsException(
                    "Invalid email or password.");
        }

        return jwtService.generateToken(user);
    }
}
