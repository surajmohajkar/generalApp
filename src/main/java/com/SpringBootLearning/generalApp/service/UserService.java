
package com.SpringBootLearning.generalApp.service;

import com.SpringBootLearning.generalApp.entity.User;
import com.SpringBootLearning.generalApp.repository.UserRepository;

import org.springframework.stereotype.Service;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Save user without encoding
    // Use this for updates to an existing user whose password
    // has already been encoded.
    public void saveEntry(User user) {
        userRepository.save(user);
    }

    // Register a new user with an encoded password
    public void saveNewUser(User user) {

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        user.setRoles(Arrays.asList("USER"));

        userRepository.save(user);
    }

    // Get all users
    public List<User> getAll() {
        return userRepository.findAll();
    }

    // Find user by ID
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    // Verify raw password against stored BCrypt hash
    public boolean verifyPassword(
            String username,
            String rawPassword) {

        User user = userRepository.findByUserName(username);

        if (user == null) {
            return false;
        }

        return passwordEncoder.matches(
                rawPassword,
                user.getPassword()
        );
    }

    // Delete user by ID
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    // Find user by username
    public User findByUserName(String userName) {
        return userRepository.findByUserName(userName);
    }

    // Check if username already exists
    public boolean existsByUserName(String userName) {
        return userRepository.existsByUserName(userName);
    }
}
