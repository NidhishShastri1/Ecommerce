package com.ecommerce.product.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

public class ProductDto {

    @Data
    @Builder
    public static class Request {
        private String name;
        private String description;
        private BigDecimal price;
        private BigDecimal discountPrice;
        private String sku;
        private int stockQuantity;
        private Long categoryId;
        private List<String> imageUrls; // For simplicity, accepting URLs directly
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private BigDecimal discountPrice;
        private String sku;
        private int stockQuantity;
        private String categoryName;
        private List<String> images;
        private boolean isActive;
    }
}
