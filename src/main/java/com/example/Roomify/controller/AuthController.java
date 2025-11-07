package com.example.Roomify.controller;

import com.example.Roomify.dto.RegistrationDto;
import com.example.Roomify.model.CustomerInfo;
import com.example.Roomify.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody RegistrationDto registrationDto) {
        try {
            CustomerInfo customer = customerService.registerCustomer(registrationDto);
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully! Customer ID: " + customer.getCustomerId());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Login is handled by Spring Security's /login endpoint
}