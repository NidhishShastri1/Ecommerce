package com.ecommerce.user.controller;

import com.ecommerce.user.dto.UserDto;
import com.ecommerce.user.service.UserService;
import com.ecommerce.util.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserDto.UserProfileResponse>> getProfile(Authentication authentication) {
        UserDto.UserProfileResponse response = userService.getUserProfile(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "User profile retrieved"));
    }

    @PostMapping("/address")
    public ResponseEntity<ApiResponse<String>> addAddress(Authentication authentication,
            @Valid @RequestBody UserDto.AddressRequest request) {
        userService.addAddress(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Address added successfully", "Success"));
    }

    @GetMapping("/address")
    public ResponseEntity<ApiResponse<List<UserDto.AddressResponse>>> getAddresses(Authentication authentication) {
        List<UserDto.AddressResponse> addresses = userService.getUserAddresses(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(addresses, "Addresses retrieved"));
    }
}
