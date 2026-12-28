
package com.SpringBootLearning.generalApp.service;

import com.SpringBootLearning.generalApp.dto.UserResponse;
import com.SpringBootLearning.generalApp.entity.User;
import com.SpringBootLearning.generalApp.repository.UserRepository;

import java.util.ArrayList;

import com.SpringBootLearning.generalApp.dto.JournalEntryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Save existing user
    public void saveEntry(User user) {
        userRepository.save(user);
    }
    // Register new user
    public void saveNewUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(Arrays.asList("USER"));
        userRepository.save(user);
    }

    // Save New Admin
    public void saveAdmin(User user) {
        if (userRepository.existsByUserName(user.getUserName())) {
            throw new IllegalArgumentException("Username already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(Arrays.asList("USER", "ADMIN"));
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

    // Verify user password
    public boolean verifyPassword(String username, String rawPassword) {
        User user = userRepository.findByUserName(username);
        if (user == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    // Delete user by ID
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
    // Find user by username
    public User findByUserName(String userName) {
        return userRepository.findByUserName(userName);
    }
    // Check whether username already exists
    public boolean existsByUserName(String userName) {
        return userRepository.existsByUserName(userName);
    }

    // Get all users for Admin
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsersForAdmin() {
        return userRepository.findAll().stream()
                .map(user -> {UserResponse dto = new UserResponse();
                    dto.setId(user.getId());
                    dto.setUserName(user.getUserName());
                    dto.setRoles(new ArrayList<>(user.getRoles()));
                    List<JournalEntryResponse> journalDTOs =user.getJournalEntries().stream()
                                    .map(entry -> {JournalEntryResponse journalDTO =new JournalEntryResponse();
                                        journalDTO.setId(entry.getId());
                                        journalDTO.setTitle(entry.getTitle());
                                        journalDTO.setContent(entry.getContent());
                                        journalDTO.setDate(entry.getDate());
                                        return journalDTO;
                                    }).toList();

                    dto.setJournalEntries(journalDTOs);
                    return dto;
                }).toList();
    }
}
