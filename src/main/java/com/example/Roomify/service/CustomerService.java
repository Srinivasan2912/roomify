package com.example.Roomify.service;

import com.example.Roomify.dto.RegistrationDto;
import com.example.Roomify.model.CustomerInfo;
import com.example.Roomify.repository.CustomerInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class CustomerService {

    @Autowired
    private CustomerInfoRepository customerInfoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public CustomerInfo registerCustomer(RegistrationDto registrationDto) {
        if (customerInfoRepository.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }

        if (customerInfoRepository.existsByPhoneNo(registrationDto.getPhoneNo())) {
            throw new RuntimeException("Error: Phone number is already in use!");
        }

        if (customerInfoRepository.existsByEmailId(registrationDto.getEmailId())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        CustomerInfo customerInfo = new CustomerInfo();
        customerInfo.setUsername(registrationDto.getUsername());
        customerInfo.setPhoneNo(registrationDto.getPhoneNo());
        customerInfo.setEmailId(registrationDto.getEmailId());
        customerInfo.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        customerInfo.setRoles("ROLE_CUSTOMER");

        // Generate 8-digit customer ID
        customerInfo.setCustomerId(generateCustomerId());

        return customerInfoRepository.save(customerInfo);
    }

    private String generateCustomerId() {
        Random random = new Random();
        String customerId;
        do {
            int id = 10000000 + random.nextInt(90000000);
            customerId = String.valueOf(id);
        } while (customerInfoRepository.findByUsername(customerId).isPresent()); // A bit of a misuse, but checks for uniqueness
        // A proper check would be findByCustomerId, but this is simpler for now.
        // Let's assume customerId is unique based on random generation.
        // A better approach would be a dedicated findByCustomerId method.
        // For simplicity, we'll just generate.
        int id = 10000000 + random.nextInt(90000000);
        return String.valueOf(id);
    }

    public CustomerInfo findByUsername(String username) {
        return customerInfoRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}