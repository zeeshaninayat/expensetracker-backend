package com.expensetracker.controller;

import com.expensetracker.dto.UserDTO;
import com.expensetracker.entity.User;
import com.expensetracker.exception.DuplicateResourceException;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
                        user.getFullName(),
                        user.getEmail()
                ))
                .collect(Collectors.toList());
    }

    // GET single user by ID
    @GetMapping("/{id}")
    public UserDTO getUserById(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return new UserDTO(
                user.getUserId(),
                user.getUserName(),
                user.getCreateDate(),
                user.getActive(),
                user.getFullName(),
                user.getEmail()
        );
    }


    // POST add a new user
    @PostMapping
    public UserDTO addUser(@RequestBody User user) {
        // Check if username already exists
        Optional<User> existingUser = userRepository.findByUserName(user.getUserName());
        if (existingUser.isPresent()) {
            throw new DuplicateResourceException("Username '" + user.getUserName() + "' already exists. Please choose a different username.");
        }

        // Validate required fields
        if (user.getUserName() == null || user.getUserName().trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }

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
                savedUser.getFullName(),
                savedUser.getEmail()
        );
    }

    // PUT update a user by ID
    @PutMapping("/{id}")
    public UserDTO updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        // Check if username is being changed and if the new username already exists
        if (userDetails.getUserName() != null && !userDetails.getUserName().equals(user.getUserName())) {
            Optional<User> existingUser = userRepository.findByUserName(userDetails.getUserName());
            if (existingUser.isPresent() && !existingUser.get().getUserId().equals(id)) {
                throw new DuplicateResourceException("Username '" + userDetails.getUserName() + "' already exists. Please choose a different username.");
            }
            user.setUserName(userDetails.getUserName());
        }

        if (userDetails.getActive() != null) {
            user.setActive(userDetails.getActive());
        }

        if (userDetails.getFullName() != null) {
            user.setFullName(userDetails.getFullName());
        }

        if (userDetails.getEmail() != null) {
            user.setEmail(userDetails.getEmail());
        }

        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }
        user.setUpdateDate(LocalDateTime.now());

        User updatedUser = userRepository.save(user);

        return new UserDTO(
                updatedUser.getUserId(),
                updatedUser.getUserName(),
                updatedUser.getCreateDate(),
                updatedUser.getActive(),
                updatedUser.getFullName(),
                updatedUser.getEmail()
        );
    }

    // DELETE a user by ID
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
        return "User with id " + id + " deleted successfully";
    }
}
