package com.ecommerce.auth.service;

import com.ecommerce.auth.dto.AuthDto;
import com.ecommerce.auth.entity.Otp;
import com.ecommerce.auth.repository.OtpRepository;
import com.ecommerce.exception.ApiException;
import com.ecommerce.security.JwtTokenProvider;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final OtpRepository otpRepository;

    private final com.ecommerce.admin.repository.AdminRepository adminRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, JwtTokenProvider jwtTokenProvider, OtpRepository otpRepository,
            com.ecommerce.admin.repository.AdminRepository adminRepository,
            org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.otpRepository = otpRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String sendOtp(AuthDto.SendOtpRequest request) {
        String otpCode = String.format("%06d", (int) (Math.random() * 1000000));
        Otp otp = Otp.builder()
                .mobileNumber(request.getMobileNumber())
                .otpCode(otpCode)
                .expiryTime(java.time.LocalDateTime.now().plusMinutes(5))
                .build();

        otpRepository.deleteByMobileNumber(request.getMobileNumber());
        otpRepository.save(otp);

        // In a real app, send the OTP via SMS
        System.out.println("OTP for " + request.getMobileNumber() + ": " + otpCode);
        return "OTP sent successfully";
    }

    public AuthDto.AuthResponse verifyOtp(AuthDto.VerifyOtpRequest request) {
        Otp otp = otpRepository.findTopByMobileNumberOrderByExpiryTimeDesc(request.getMobileNumber())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "OTP not found"));

        if (otp.getExpiryTime().isBefore(java.time.LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OTP expired");
        }

        if (!otp.getOtpCode().equals(request.getOtp())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid OTP");
        }

        User user = userRepository.findByMobileNumber(request.getMobileNumber())
                .orElseGet(() -> {
                    if (request.getName() == null || request.getName().isBlank()) {
                        throw new ApiException(HttpStatus.BAD_REQUEST, "User name required for registration");
                    }
                    return userRepository.save(User.builder()
                            .name(request.getName())
                            .mobileNumber(request.getMobileNumber())
                            .role(Role.USER)
                            .isActive(true)
                            .build());
                });

        otpRepository.deleteByMobileNumber(request.getMobileNumber());

        // Create authentication object for JWT generation
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getMobileNumber(),
                null,
                java.util.Collections.singleton(new org.springframework.security.core.authority.SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name())));

        String token = jwtTokenProvider.generateToken(authentication);
        return new AuthDto.AuthResponse(token);
    }

    public AuthDto.AuthResponse loginAdmin(AuthDto.LoginRequest request) {
        com.ecommerce.admin.entity.Admin admin = adminRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                admin.getUsername(),
                null,
                java.util.Collections.singleton(new org.springframework.security.core.authority.SimpleGrantedAuthority(
                        "ROLE_" + admin.getRole())));

        String token = jwtTokenProvider.generateToken(authentication);
        return new AuthDto.AuthResponse(token);
    }
}
