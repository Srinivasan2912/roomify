package com.example.Roomify.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class RegistrationDto {

    @NotEmpty
    @Size(min = 3, message = "Username must have at least 3 characters")
    private String username;

    @NotEmpty
    @Size(min = 10, max = 10, message = "Phone number must be 10 digits")
    private String phoneNo;

    @NotEmpty
    @Email(message = "Email should be valid")
    private String emailId;

    @NotEmpty
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}