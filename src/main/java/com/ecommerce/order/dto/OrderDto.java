package com.ecommerce.order.dto;

import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.entity.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class OrderDto {

    @Data
    public static class Request {
        private String paymentMethod;
        private UUID addressId;
    }

    @Data
    @Builder
    public static class Response {
        private UUID id;
        private UUID userId;
        private BigDecimal totalAmount;
        private OrderStatus status;
        private PaymentStatus paymentStatus;
        private LocalDateTime createdAt;
        private List<OrderItemResponse> items;
        private String shippingAddress;
    }

    @Data
    @Builder
    public static class OrderItemResponse {
        private Long productId;
        private String productName;
        private int quantity;
        private BigDecimal price;
    }
}
