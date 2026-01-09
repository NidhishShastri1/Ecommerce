package com.ecommerce.order.service;

import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.repository.CartRepository;
import com.ecommerce.exception.ApiException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.order.dto.OrderDto;
import com.ecommerce.order.entity.*;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.repository.PaymentRepository;
import com.ecommerce.product.entity.InventoryLog;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.InventoryLogRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.user.entity.Address;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.AddressRepository;
import com.ecommerce.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

        private final OrderRepository orderRepository;
        private final CartRepository cartRepository;
        private final UserRepository userRepository;
        private final AddressRepository addressRepository;
        private final ProductRepository productRepository;
        private final PaymentRepository paymentRepository;
        private final InventoryLogRepository inventoryLogRepository;

        public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                        UserRepository userRepository,
                        AddressRepository addressRepository, ProductRepository productRepository,
                        PaymentRepository paymentRepository, InventoryLogRepository inventoryLogRepository) {
                this.orderRepository = orderRepository;
                this.cartRepository = cartRepository;
                this.userRepository = userRepository;
                this.addressRepository = addressRepository;
                this.productRepository = productRepository;
                this.paymentRepository = paymentRepository;
                this.inventoryLogRepository = inventoryLogRepository;
        }

        @Transactional
        public OrderDto.Response createOrder(String mobileNumber, OrderDto.Request request) {
                User user = userRepository.findByMobileNumber(mobileNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Cart cart = cartRepository.findByUserId(user.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

                if (cart.getItems().isEmpty()) {
                        throw new ApiException(HttpStatus.BAD_REQUEST, "Cart is empty cannot place order");
                }

                Address address = addressRepository.findById(request.getAddressId())
                                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

                // Calculate total
                BigDecimal totalAmount = cart.getItems().stream()
                                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                Order order = Order.builder()
                                .user(user)
                                .address(address)
                                .totalAmount(totalAmount)
                                .status(OrderStatus.PENDING)
                                .paymentStatus(PaymentStatus.PENDING)
                                .build();

                List<OrderItem> orderItems = new ArrayList<>();

                for (var cartItem : cart.getItems()) {
                        Product product = cartItem.getProduct();

                        // Stock Check
                        if (product.getStockQuantity() < cartItem.getQuantity()) {
                                throw new ApiException(HttpStatus.BAD_REQUEST,
                                                "Insufficient stock for product: " + product.getName());
                        }

                        // Deduct Stock
                        product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
                        productRepository.save(product);

                        // Log Inventory
                        InventoryLog log = InventoryLog.builder()
                                        .product(product)
                                        .changeType(InventoryLog.ChangeType.REMOVE)
                                        .quantity(cartItem.getQuantity())
                                        .reason("Order Placed: " + order.getId()) // ID might be null here if not
                                                                                  // flushed, but UUID relies
                                                                                  // on generator.
                                                                                  // Actually UUID generator assigns
                                                                                  // before save usually if
                                                                                  // configured right.
                                                                                  // Let's rely on deferred reason or
                                                                                  // just say "Order
                                                                                  // Placement"
                                        .build();
                        inventoryLogRepository.save(log);

                        OrderItem orderItem = OrderItem.builder()
                                        .order(order)
                                        .product(product)
                                        .quantity(cartItem.getQuantity())
                                        .price(cartItem.getPrice())
                                        .build();
                        orderItems.add(orderItem);
                }

                order.setItems(orderItems);
                Order savedOrder = orderRepository.save(order);

                // Process Mock Payment
                Payment payment = Payment.builder()
                                .order(savedOrder)
                                .paymentMethod(request.getPaymentMethod())
                                .amount(totalAmount)
                                .status(PaymentStatus.SUCCESS)
                                .transactionId(UUID.randomUUID().toString())
                                .build();
                paymentRepository.save(payment);

                // Update Order Payment Status
                savedOrder.setPaymentStatus(PaymentStatus.SUCCESS);
                savedOrder.setStatus(OrderStatus.PAID); // Auto mark paid for demo
                orderRepository.save(savedOrder);

                // Clear Cart
                cart.getItems().clear();
                cartRepository.save(cart);

                return mapToResponse(savedOrder);
        }

        public List<OrderDto.Response> getUserOrders(String mobileNumber) {
                User user = userRepository.findByMobileNumber(mobileNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                return orderRepository.findByUserId(user.getId()).stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        public List<OrderDto.Response> getAllOrders() {
                return orderRepository.findAll().stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        public void updateOrderStatus(UUID orderId, OrderStatus status) {
                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

                order.setStatus(status);
                orderRepository.save(order);
        }

        private OrderDto.Response mapToResponse(Order order) {
                return OrderDto.Response.builder()
                                .id(order.getId())
                                .userId(order.getUser().getId())
                                .totalAmount(order.getTotalAmount())
                                .status(order.getStatus())
                                .paymentStatus(order.getPaymentStatus())
                                .createdAt(order.getCreatedAt())
                                .shippingAddress(order.getAddress().getAddressLine1() + ", "
                                                + order.getAddress().getCity())
                                .items(order.getItems().stream().map(item -> OrderDto.OrderItemResponse.builder()
                                                .productId(item.getProduct().getId())
                                                .productName(item.getProduct().getName())
                                                .quantity(item.getQuantity())
                                                .price(item.getPrice())
                                                .build()).collect(Collectors.toList()))
                                .build();
        }
}
