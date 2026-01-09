package com.ecommerce.admin.controller;

import com.ecommerce.admin.dto.AnalyticsDto;
import com.ecommerce.admin.service.AdminAnalyticsService;
import com.ecommerce.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnalyticsController {

    private final AdminAnalyticsService analyticsService;

    public AdminAnalyticsController(AdminAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/sales")
    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<AnalyticsDto.SalesAnalytics>> getSalesAnalytics() {
        return ResponseEntity
                .ok(ApiResponse.success(analyticsService.getSalesAnalytics(), "Sales analytics retrieved"));
    }

    @GetMapping("/products")
    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<AnalyticsDto.ProductAnalytics>> getProductAnalytics() {
        return ResponseEntity
                .ok(ApiResponse.success(analyticsService.getProductAnalytics(), "Product analytics retrieved"));
    }

    @GetMapping("/users")
    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<AnalyticsDto.UserAnalytics>> getUserAnalytics() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getUserAnalytics(), "User analytics retrieved"));
    }
}
