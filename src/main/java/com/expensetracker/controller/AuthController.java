package com.expensetracker.controller;

import com.expensetracker.dto.AuthResponse;
import com.expensetracker.entity.User;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public AuthResponse authenticate(@RequestBody User loginRequest) {

        Optional<User> optionalUser =
                userRepository.findByUserName(loginRequest.getUserName());

        // User not found
        if (optionalUser.isEmpty()) {
            return new AuthResponse(
                    false,
                    loginRequest.getUserName(),
                    null,
                    null,
                    "User not found"
            );
        }

        User user = optionalUser.get();

        // User not active
        if (!Boolean.TRUE.equals(user.getActive())) {
            return new AuthResponse(
                    false,
                    user.getUserName(),
                    null,
                    null,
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
                    null,
                    null,
                    "Password authentication failed"
            );
        }

        // Update login date
        user.setLoginDate(LocalDateTime.now());
        userRepository.save(user);

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUserName(), user.getUserId());

        // Success
        return new AuthResponse(
                true,
                user.getUserName(),
                token,
                user.getUserId(),
                null
        );
    }
}
