package com.ecommerce.cart.service;

import com.ecommerce.cart.dto.CartDto;
import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.repository.CartRepository;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

        private final CartRepository cartRepository;
        private final ProductRepository productRepository;
        private final UserRepository userRepository;

        public CartService(CartRepository cartRepository, ProductRepository productRepository,
                        UserRepository userRepository) {
                this.cartRepository = cartRepository;
                this.productRepository = productRepository;
                this.userRepository = userRepository;
        }

        @Transactional
        public void addItemToCart(String mobileNumber, CartDto.AddRequest request) {
                User user = userRepository.findByMobileNumber(mobileNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Cart cart = cartRepository.findByUserId(user.getId())
                                .orElseGet(() -> {
                                        Cart newCart = Cart.builder().user(user).build();
                                        return cartRepository.save(newCart);
                                });

                Product product = productRepository.findById(request.getProductId())
                                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

                Optional<CartItem> existingItem = cart.getItems().stream()
                                .filter(item -> item.getProduct().getId().equals(product.getId()))
                                .findFirst();

                if (existingItem.isPresent()) {
                        CartItem item = existingItem.get();
                        item.setQuantity(item.getQuantity() + request.getQuantity());
                } else {
                        CartItem newItem = CartItem.builder()
                                        .cart(cart)
                                        .product(product)
                                        .quantity(request.getQuantity())
                                        .price(product.getPrice()) // Storing current price
                                        .build();
                        cart.getItems().add(newItem);
                }
                cartRepository.save(cart);
        }

        @Transactional
        public void removeItemFromCart(String mobileNumber, Long productId) {
                User user = userRepository.findByMobileNumber(mobileNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Cart cart = cartRepository.findByUserId(user.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

                cart.getItems().removeIf(item -> item.getProduct().getId().equals(productId));
                cartRepository.save(cart);
        }

        public CartDto.CartResponse getCart(String mobileNumber) {
                User user = userRepository.findByMobileNumber(mobileNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Cart cart = cartRepository.findByUserId(user.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("Cart is empty"));

                BigDecimal totalAmount = cart.getItems().stream()
                                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                return CartDto.CartResponse.builder()
                                .cartId(cart.getId().toString())
                                .totalAmount(totalAmount)
                                .items(cart.getItems().stream().map(this::mapToItemResponse)
                                                .collect(Collectors.toList()))
                                .build();
        }

        private CartDto.CartItemResponse mapToItemResponse(CartItem item) {
                return CartDto.CartItemResponse.builder()
                                .id(item.getId())
                                .productId(item.getProduct().getId())
                                .productName(item.getProduct().getName())
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .subTotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                                .build();
        }
}
