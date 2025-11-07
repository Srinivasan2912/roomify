package com.example.Roomify.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public UserDetailsService userDetailsService() {
        return new CustomerUserDetailsService();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable) // Disable CSRF
                .authorizeHttpRequests(auth -> auth
                        // Public access
                        .requestMatchers(
                                new AntPathRequestMatcher("/"),
                                new AntPathRequestMatcher("/index.html"),
                                new AntPathRequestMatcher("/login"), // ADDED
                                new AntPathRequestMatcher("/login.html"),
                                new AntPathRequestMatcher("/register"), // ADDED
                                new AntPathRequestMatcher("/register.html"),
                                new AntPathRequestMatcher("/rooms"), // ADDED
                                new AntPathRequestMatcher("/rooms.html"),
                                new AntPathRequestMatcher("/css/**"),
                                new AntPathRequestMatcher("/js/**"),
                                new AntPathRequestMatcher("/img/**"),
                                new AntPathRequestMatcher("/api/auth/register"),
                                new AntPathRequestMatcher("/api/rooms/all")
                        ).permitAll()
                        // Customer/Admin access
                        .requestMatchers(
                                new AntPathRequestMatcher("/customer_dashboard.html"),
                                new AntPathRequestMatcher("/customer-dashboard"), // ADDED
                                new AntPathRequestMatcher("/api/bookings/**")
                        ).hasAnyRole("CUSTOMER", "ADMIN")
                        // Admin only access
                        .requestMatchers(
                                new AntPathRequestMatcher("/admin_dashboard.html"),
                                new AntPathRequestMatcher("/admin-dashboard"), // ADDED
                                new AntPathRequestMatcher("/manage_rooms.html"),
                                new AntPathRequestMatcher("/manage-rooms"), // ADDED
                                new AntPathRequestMatcher("/manage_bookings.html"),
                                new AntPathRequestMatcher("/manage-bookings"), // ADDED
                                new AntPathRequestMatcher("/api/admin/**")
                        ).hasRole("ADMIN")
                        .anyRequest().authenticated() // All other requests need authentication
                )
                .formLogin(form -> form
                        .loginPage("/login.html") // Custom login page
                        .loginProcessingUrl("/login") // Spring Security handles this
                        .defaultSuccessUrl("/default-success", true) // Redirect after login
                        .failureUrl("/login.html?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                        .logoutSuccessUrl("/index.html")
                        .permitAll()
                )
                .authenticationProvider(authenticationProvider());

        return http.build();
    }
}