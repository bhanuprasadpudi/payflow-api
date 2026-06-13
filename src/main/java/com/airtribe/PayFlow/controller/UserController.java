package com.airtribe.PayFlow.controller;

import com.airtribe.PayFlow.entity.User;
import com.airtribe.PayFlow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<User> registerUser(@RequestBody User user) {
        User saved = userService.registerUser(user);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/upi/{upiId}")
    public ResponseEntity<User> getByUpi(@PathVariable String upiId) {
        return userService.findByUpiId(upiId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/balance/above/{amount}")
    public ResponseEntity<List<User>> getUsersWithBalanceAbove(@PathVariable BigDecimal amount) {
        List<User> users = userService.getAllUsers().stream()
                .filter(u -> u.getBalance() != null && u.getBalance().compareTo(amount) > 0)
                .toList();
        return ResponseEntity.ok(users);
    }
}
