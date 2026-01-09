package com.ecommerce.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class AuthDto {
    @Data
    public static class SendOtpRequest {
        @NotBlank(message = "Mobile number is required")
        private String mobileNumber;
    }

    @Data
    public static class VerifyOtpRequest {
        @NotBlank(message = "Mobile number is required")
        private String mobileNumber;
        @NotBlank(message = "OTP is required")
        private String otp;
        private String name; // For registration if user doesn't exist
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "Username is required")
        private String username;
        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    public static class AuthResponse {
        private String token;
        private String type = "Bearer";

        public AuthResponse(String token) {
            this.token = token;
        }
    }
}
