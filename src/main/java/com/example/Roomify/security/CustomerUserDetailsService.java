package com.example.Roomify.security;

import com.example.Roomify.model.CustomerInfo;
import com.example.Roomify.repository.CustomerInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerUserDetailsService implements UserDetailsService {

    @Autowired
    private CustomerInfoRepository customerInfoRepository;

    @Override
    public UserDetails loadUserByUsername(String usernameOrPhone) throws UsernameNotFoundException {
        // Allow login with either username or phone number
        Optional<CustomerInfo> customerInfo = customerInfoRepository.findByUsernameOrPhoneNo(usernameOrPhone, usernameOrPhone);
        return customerInfo.map(CustomerUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username or phone: " + usernameOrPhone));
    }
}