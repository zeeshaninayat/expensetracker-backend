package com.expensetracker.controller;

import com.expensetracker.dto.UserDTO;
import com.expensetracker.entity.User;
import com.expensetracker.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder(); // create encoder

    }

    // GET all users (without password)
    @GetMapping
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new UserDTO(
                        user.getUserId(),
                        user.getUserName(),
                        user.getCreateDate(),
                        user.getActive(),
                        user.getEmail(),
                        user.getFullName()
                ))
                .collect(Collectors.toList());
    }

    // POST add a new user
    @PostMapping
    public UserDTO addUser(@RequestBody User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getCreateDate() == null) {
            user.setCreateDate(LocalDateTime.now());
        }
        user.setActive(true);
        User savedUser = userRepository.save(user);
        return new UserDTO(
                savedUser.getUserId(),
                savedUser.getUserName(),
                savedUser.getCreateDate(),
                savedUser.getActive(),
                user.getEmail(),
                user.getFullName()
        );
    }

    // PUT update a user by ID
    @PutMapping("/{id}")
    public UserDTO updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        user.setUserName(userDetails.getUserName());
        user.setActive(userDetails.getActive());

        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }

        User updatedUser = userRepository.save(user);

        return new UserDTO(
                updatedUser.getUserId(),
                updatedUser.getUserName(),
                updatedUser.getCreateDate(),
                updatedUser.getActive(),
                user.getEmail(),
                user.getFullName()
        );
    }

    // DELETE a user by ID
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        userRepository.delete(user);
        return "User with id " + id + " deleted successfully";
    }
}
