package com.ecommerce.admin.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

public class AnalyticsDto {

    @Data
    @Builder
    public static class SalesAnalytics {
        private List<Map<String, Object>> dailySales;
        private List<Map<String, Object>> orderStatusDistribution;
    }

    @Data
    @Builder
    public static class ProductAnalytics {
        private List<Map<String, Object>> lowStockProducts;
        // Could add top selling here if we had detailed order items query
    }

    @Data
    @Builder
    public static class UserAnalytics {
        private List<Map<String, Object>> registrations;
    }
}
