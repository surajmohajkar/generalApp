package com.SpringBootLearning.generalApp.controller;

import com.SpringBootLearning.generalApp.dto.UserResponse;
import com.SpringBootLearning.generalApp.entity.User;
import com.SpringBootLearning.generalApp.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/all-users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> all =
                userService.getAllUsersForAdmin();

        return ResponseEntity.ok(all);
    }

    @PostMapping("/create-admin-user")
    public ResponseEntity<String> createAdminUser(@RequestBody User user) {
        userService.saveAdmin(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Admin user created successfully");
    }
}