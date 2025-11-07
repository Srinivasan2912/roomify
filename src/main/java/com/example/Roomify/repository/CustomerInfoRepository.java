package com.example.Roomify.repository;

import com.example.Roomify.model.CustomerInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerInfoRepository extends JpaRepository<CustomerInfo, Long> {
    // Find by username or phone number for login
    Optional<CustomerInfo> findByUsername(String username);
    Optional<CustomerInfo> findByPhoneNo(String phoneNo);
    Optional<CustomerInfo> findByUsernameOrPhoneNo(String username, String phoneNo);

    boolean existsByUsername(String username);
    boolean existsByPhoneNo(String phoneNo);
    boolean existsByEmailId(String emailId);
}