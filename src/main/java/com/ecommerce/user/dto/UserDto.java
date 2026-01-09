package com.ecommerce.user.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

public class UserDto {

    @Data
    @Builder
    public static class UserProfileResponse {
        private UUID id;
        private String name;
        private String mobileNumber;
        private String role;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    public static class AddressRequest {
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private boolean isDefault;
        private Double latitude;
        private Double longitude;
    }

    @Data
    @Builder
    public static class AddressResponse {
        private UUID id;
        private String addressLine1;
        private String addressLine2;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private boolean isDefault;
        private Double latitude;
        private Double longitude;
    }
}
