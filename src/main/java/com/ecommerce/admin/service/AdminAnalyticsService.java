package com.ecommerce.admin.service;

import com.ecommerce.admin.dto.AnalyticsDto;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminAnalyticsService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public AdminAnalyticsService(OrderRepository orderRepository, ProductRepository productRepository,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public AnalyticsDto.SalesAnalytics getSalesAnalytics() {
        return AnalyticsDto.SalesAnalytics.builder()
                .dailySales(orderRepository.findDailySales())
                .orderStatusDistribution(orderRepository.findOrderStatusDistribution())
                .build();
    }

    public AnalyticsDto.ProductAnalytics getProductAnalytics() {
        List<Product> lowStock = productRepository.findLowStockProducts();
        List<Map<String, Object>> lowStockList = lowStock.stream().map(p -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", p.getId());
            map.put("name", p.getName());
            map.put("stock", p.getStockQuantity());
            return map;
        }).collect(Collectors.toList());

        return AnalyticsDto.ProductAnalytics.builder()
                .lowStockProducts(lowStockList)
                .build();
    }

    public AnalyticsDto.UserAnalytics getUserAnalytics() {
        return AnalyticsDto.UserAnalytics.builder()
                .registrations(userRepository.findUserRegistrationStats())
                .build();
    }
}
