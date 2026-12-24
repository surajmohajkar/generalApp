
package com.SpringBootLearning.generalApp.controller;

import com.SpringBootLearning.generalApp.entity.User;
import com.SpringBootLearning.generalApp.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public")
public class PublicController {

    private final UserService userService;

    public PublicController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/health-check")
    public String healthCheck() {
        return "ok";
    }

    @PostMapping("/create-User")
    public ResponseEntity<?> createUser(@RequestBody User user) {

        if (user.getUserName() == null || user.getUserName().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Username and password are required");
        }

        if (userService.existsByUserName(user.getUserName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Username already exists");
        }

        userService.saveNewUser(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User created successfully");
    }
}
