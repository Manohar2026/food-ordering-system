package com.restaurant.ordering.service;

import com.restaurant.ordering.dto.CartItemRequest;
import com.restaurant.ordering.dto.CartItemResponse;
import com.restaurant.ordering.dto.CartResponse;
import com.restaurant.ordering.entity.Cart;
import com.restaurant.ordering.entity.CartItem;
import com.restaurant.ordering.entity.Product;
import com.restaurant.ordering.repository.CartRepository;
import com.restaurant.ordering.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public CartResponse createCart() {
        Cart cart = new Cart();
        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long cartId) {
        return toResponse(findCart(cartId));
    }

    @Transactional
    public CartResponse addItem(Long cartId, CartItemRequest request) {
        Cart cart = findCart(cartId);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Product not found: " + request.getProductId()));

        if (!product.isAvailable()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Product is unavailable: " + product.getName());
        }

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
        } else {
            cart.getItems().add(new CartItem(cart, product, request.getQuantity()));
        }

        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse updateQuantity(Long cartId, Long itemId, int quantity) {
        Cart cart = findCart(cartId);
        CartItem item = findItem(cart, itemId);

        if (!item.getProduct().isAvailable()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Product is unavailable: " + item.getProduct().getName());
        }

        item.setQuantity(quantity);
        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(Long cartId, Long itemId) {
        Cart cart = findCart(cartId);
        CartItem item = findItem(cart, itemId);
        cart.getItems().remove(item);
        cartRepository.save(cart);
        return toResponse(cart);
    }

    private Cart findCart(Long cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found: " + cartId));
    }

    private CartItem findItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found: " + itemId));
    }

    private CartResponse toResponse(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;
        var itemResponses = new java.util.ArrayList<CartItemResponse>();

        for (CartItem item : cart.getItems()) {
            BigDecimal subtotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(subtotal);
            itemResponses.add(new CartItemResponse(
                    item.getId(),
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getProduct().getPrice(),
                    item.getQuantity(),
                    subtotal
            ));
        }

        return new CartResponse(cart.getId(), itemResponses, total);
    }
}
