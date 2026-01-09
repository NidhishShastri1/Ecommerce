package com.ecommerce.cart.controller;

import com.ecommerce.cart.dto.CartDto;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.util.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<String>> addToCart(Authentication authentication,
            @RequestBody CartDto.AddRequest request) {
        cartService.addItemToCart(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", "Success"));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<ApiResponse<String>> removeFromCart(Authentication authentication,
            @PathVariable Long productId) {
        cartService.removeItemFromCart(authentication.getName(), productId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", "Success"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartDto.CartResponse>> getCart(Authentication authentication) {
        CartDto.CartResponse response = cartService.getCart(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Cart retrieved"));
    }
}
