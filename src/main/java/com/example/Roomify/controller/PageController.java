package com.example.Roomify.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class PageController {

    // REMOVED the "/" mapping.
    // Spring Boot will auto-serve index.html from static.

    // Forward /login to login.html
    @GetMapping("/login")
    public String login() {
        return "forward:/login.html";
    }

    // Forward /register to register.html
    @GetMapping("/register")
    public String register() {
        return "forward:/register.html";
    }

    // Forward /rooms to rooms.html
    @GetMapping("/rooms")
    public String rooms() {
        return "forward:/rooms.html";
    }

    // Forward /customer-dashboard to customer_dashboard.html
    @GetMapping("/customer-dashboard")
    public String customerDashboard() {
        return "forward:/customer_dashboard.html";
    }

    // Forward /admin-dashboard to admin_dashboard.html
    @GetMapping("/admin-dashboard")
    public String adminDashboard() {
        return "forward:/admin_dashboard.html";
    }

    // Forward /manage-rooms to manage_rooms.html
    @GetMapping("/manage-rooms")
    public String manageRooms() {
        return "forward:/manage_rooms.html";
    }

    // Forward /manage-bookings to manage_bookings.html
    @GetMapping("/manage-bookings")
    public String manageBookings() {
        return "forward:/manage_bookings.html";
    }

    /**
     * Redirects users based on their role after successful login.
     * Admins go to the admin dashboard, customers go to their dashboard.
     */
    @GetMapping("/default-success")
    public RedirectView defaultSuccessUrl(Authentication authentication) {
        for (GrantedAuthority auth : authentication.getAuthorities()) {
            if ("ROLE_ADMIN".equals(auth.getAuthority())) {
                return new RedirectView("/admin_dashboard.html");
            }
        }
        return new RedirectView("/customer_dashboard.html");
    }
}