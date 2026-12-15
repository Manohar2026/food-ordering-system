package com.restaurant.ordering.service;

import com.restaurant.ordering.dto.CartItemRequest;
import com.restaurant.ordering.dto.CartResponse;
import com.restaurant.ordering.entity.Cart;
import com.restaurant.ordering.entity.CartItem;
import com.restaurant.ordering.entity.Category;
import com.restaurant.ordering.entity.Product;
import com.restaurant.ordering.repository.CartRepository;
import com.restaurant.ordering.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartService cartService;

    private Category category() {
        Category c = new Category("Beverages");
        c.setId(1L);
        return c;
    }

    private Product availableProduct() {
        Product p = new Product("Cold Coffee", new BigDecimal("100.00"), category());
        p.setId(10L);
        p.setAvailable(true);
        return p;
    }

    @Test
    void addItem_newProduct_addsAndComputesTotal() {
        Cart cart = new Cart();
        cart.setId(1L);
        Product product = availableProduct();

        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        CartResponse response = cartService.addItem(1L, new CartItemRequest(10L, 2));

        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getQuantity()).isEqualTo(2);
        assertThat(response.getTotal()).isEqualByComparingTo("200.00");
    }

    @Test
    void addItem_unavailableProduct_throws400() {
        Cart cart = new Cart();
        cart.setId(1L);
        Product product = availableProduct();
        product.setAvailable(false);

        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> cartService.addItem(1L, new CartItemRequest(10L, 1)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");
    }

    @Test
    void addItem_sameProductTwice_mergesQuantity() {
        Cart cart = new Cart();
        cart.setId(1L);
        Product product = availableProduct();
        cart.getItems().add(new CartItem(cart, product, 1));

        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        CartResponse response = cartService.addItem(1L, new CartItemRequest(10L, 2));

        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getQuantity()).isEqualTo(3);
    }

    @Test
    void updateQuantity_productNowUnavailable_throws400() {
        Cart cart = new Cart();
        cart.setId(1L);
        Product product = availableProduct();
        CartItem item = new CartItem(cart, product, 1);
        item.setId(100L);
        cart.getItems().add(item);
        product.setAvailable(false);

        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));

        assertThatThrownBy(() -> cartService.updateQuantity(1L, 100L, 5))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");
    }

    @Test
    void removeItem_removesFromCart() {
        Cart cart = new Cart();
        cart.setId(1L);
        Product product = availableProduct();
        CartItem item = new CartItem(cart, product, 1);
        item.setId(100L);
        cart.getItems().add(item);

        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        CartResponse response = cartService.removeItem(1L, 100L);

        assertThat(response.getItems()).isEmpty();
    }

    @Test
    void getCart_notFound_throws404() {
        when(cartRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.getCart(404L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }
}
