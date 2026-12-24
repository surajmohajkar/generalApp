
package com.SpringBootLearning.generalApp.controller;

import com.SpringBootLearning.generalApp.entity.User;
import com.SpringBootLearning.generalApp.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService,
                          PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    // Update authenticated user's details
    @PutMapping
    public ResponseEntity<?> updateUser(
            @RequestBody User user,
            Authentication authentication) {

        String userName = authentication.getName();

        User userInDb = userService.findByUserName(userName);

        if (userInDb == null) {
            return ResponseEntity.notFound().build();
        }

        if (user.getUserName() != null &&
                !user.getUserName().isBlank()) {

            User existingUser =
                    userService.findByUserName(user.getUserName());

            if (existingUser != null &&
                    !existingUser.getId().equals(userInDb.getId())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Username already exists");
            }

            userInDb.setUserName(user.getUserName());
        }

        if (user.getPassword() != null &&
                !user.getPassword().isBlank()) {

            userInDb.setPassword(
                    passwordEncoder.encode(user.getPassword()));
        }

        userService.saveEntry(userInDb);

        return ResponseEntity.noContent().build();
    }

    // Delete authenticated user's account
    @DeleteMapping
    public ResponseEntity<?> deleteUser(Authentication authentication) {

        String userName = authentication.getName();

        User user = userService.findByUserName(userName);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        userService.deleteById(user.getId());

        return ResponseEntity.noContent().build();
    }
}
