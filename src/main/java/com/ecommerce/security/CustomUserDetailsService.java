package com.ecommerce.security;

import com.ecommerce.admin.repository.AdminRepository;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository, AdminRepository adminRepository) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        // Try to find in regular Users first (mobileNumber)
        Optional<User> userOpt = userRepository.findByMobileNumber(identifier);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            Set<GrantedAuthority> authorities = Collections.singleton(
                    new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
            return new org.springframework.security.core.userdetails.User(
                    user.getMobileNumber(),
                    "", // No password for mobile users
                    authorities);
        }

        // Try to find in Admins
        return adminRepository.findByUsername(identifier)
                .map(admin -> {
                    Set<GrantedAuthority> authorities = Collections.singleton(
                            new SimpleGrantedAuthority("ROLE_" + admin.getRole()));
                    return new org.springframework.security.core.userdetails.User(
                            admin.getUsername(),
                            admin.getPassword(),
                            authorities);
                })
                .orElseThrow(() -> new UsernameNotFoundException("User not found with identifier: " + identifier));
    }
}
