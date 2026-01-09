package com.ecommerce.cart.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

public class CartDto {

    @Data
    public static class AddRequest {
        private Long productId;
        private int quantity;
    }

    @Data
    @Builder
    public static class CartResponse {
        private String cartId;
        private BigDecimal totalAmount;
        private List<CartItemResponse> items;
    }

    @Data
    @Builder
    public static class CartItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private int quantity;
        private BigDecimal price;
        private BigDecimal subTotal;
    }
}
