package com.expensetracker.controller;

import com.expensetracker.dto.AuthResponse;
import com.expensetracker.entity.User;
import com.expensetracker.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @PostMapping("/login")
    public AuthResponse authenticate(@RequestBody User loginRequest) {

        Optional<User> optionalUser =
                userRepository.findByUserName(loginRequest.getUserName());

        // User not found
        if (optionalUser.isEmpty()) {
            return new AuthResponse(
                    false,
                    loginRequest.getUserName(),
                    "User not found"
            );
        }

        User user = optionalUser.get();

        // User not active
        if (!Boolean.TRUE.equals(user.getActive())) {
            return new AuthResponse(
                    false,
                    user.getUserName(),
                    "User is not active"
            );
        }

        // Password validation
        boolean passwordMatches =
                passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());

        if (!passwordMatches) {
            return new AuthResponse(
                    false,
                    user.getUserName(),
                    "Password authentication failed"
            );
        }

        // Success
        return new AuthResponse(
                true,
                user.getUserName(),
                null
        );
    }
}
