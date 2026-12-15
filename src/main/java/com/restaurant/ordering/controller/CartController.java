package com.restaurant.ordering.controller;

import com.restaurant.ordering.dto.CartItemRequest;
import com.restaurant.ordering.dto.CartResponse;
import com.restaurant.ordering.dto.UpdateQuantityRequest;
import com.restaurant.ordering.service.CartService;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse createCart() {
        return cartService.createCart();
    }

    @GetMapping("/{cartId}")
    public CartResponse getCart(@PathVariable Long cartId) {
        return cartService.getCart(cartId);
    }

    @PostMapping("/{cartId}/items")
    public CartResponse addItem(@PathVariable Long cartId, @Valid @RequestBody CartItemRequest request) {
        return cartService.addItem(cartId, request);
    }

    @PutMapping("/{cartId}/items/{itemId}")
    public CartResponse updateQuantity(@PathVariable Long cartId, @PathVariable Long itemId,
                                        @Valid @RequestBody UpdateQuantityRequest request) {
        return cartService.updateQuantity(cartId, itemId, request.getQuantity());
    }

    @DeleteMapping("/{cartId}/items/{itemId}")
    public CartResponse removeItem(@PathVariable Long cartId, @PathVariable Long itemId) {
        return cartService.removeItem(cartId, itemId);
    }
}
