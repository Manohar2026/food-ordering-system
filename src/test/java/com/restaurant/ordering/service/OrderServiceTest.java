package com.restaurant.ordering.service;

import com.restaurant.ordering.dto.OrderResponse;
import com.restaurant.ordering.entity.*;
import com.restaurant.ordering.repository.CartRepository;
import com.restaurant.ordering.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private OrderService orderService;

    private Category category;
    private Product product;

    @BeforeEach
    void setUp() {
        category = new Category("Beverages");
        category.setId(1L);
        product = new Product("Cold Coffee", new BigDecimal("100.00"), category);
        product.setId(10L);
        product.setAvailable(true);
    }

    private Cart cartWithOneItem(int quantity) {
        Cart cart = new Cart();
        cart.setId(1L);
        cart.getItems().add(new CartItem(cart, product, quantity));
        return cart;
    }

    @Test
    void placeOrder_success_snapshotsItemsAndClearsCart() {
        Cart cart = cartWithOneItem(2);
        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));
        when(orderRepository.findByOrderNumber(any())).thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.placeOrder(1L, "9876543210");

        // order number generated
        assertThat(response.getOrderNumber()).startsWith("ORD-");

        // customer mobile number stored
        assertThat(response.getCustomerMobileNumber()).isEqualTo("9876543210");

        // status set to PLACED
        assertThat(response.getStatus()).isEqualTo(OrderStatus.PLACED);

        // item snapshot: product name/price/quantity captured, not a live reference
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getProductName()).isEqualTo("Cold Coffee");
        assertThat(response.getItems().get(0).getUnitPrice()).isEqualByComparingTo("100.00");
        assertThat(response.getItems().get(0).getQuantity()).isEqualTo(2);
        assertThat(response.getItems().get(0).getSubtotal()).isEqualByComparingTo("200.00");

        // total computed correctly
        assertThat(response.getTotalAmount()).isEqualByComparingTo("200.00");

        // cart is cleared after a successful order
        verify(cartRepository).delete(cart);
    }

    @Test
    void placeOrder_emptyCart_throws400() {
        Cart emptyCart = new Cart();
        emptyCart.setId(1L);
        when(cartRepository.findById(1L)).thenReturn(Optional.of(emptyCart));

        assertThatThrownBy(() -> orderService.placeOrder(1L, "9876543210"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void placeOrder_unavailableProduct_throws400() {
        product.setAvailable(false);
        Cart cart = cartWithOneItem(1);
        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));

        assertThatThrownBy(() -> orderService.placeOrder(1L, "9876543210"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");

        verify(orderRepository, never()).save(any());
        verify(cartRepository, never()).delete(any());
    }

    @Test
    void placeOrder_cartNotFound_throws404() {
        when(cartRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.placeOrder(404L, "9876543210"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    @Test
    void getAllOrders_returnsOrdersForRestaurantStaff() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNumber("ORD-AAAA1111");
        order.setCustomerMobileNumber("9876543210");
        order.setTotalAmount(BigDecimal.TEN);
        when(orderRepository.findAll()).thenReturn(List.of(order));

        List<OrderResponse> result = orderService.getAllOrders();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrderNumber()).isEqualTo("ORD-AAAA1111");
    }

    @Test
    void getOrderById_notFound_throws404() {
        when(orderRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(404L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    private Order orderWithStatus(OrderStatus status) {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNumber("ORD-AAAA1111");
        order.setCustomerMobileNumber("9876543210");
        order.setTotalAmount(BigDecimal.TEN);
        order.setStatus(status);
        return order;
    }

    @Test
    void updateStatus_placedToPreparing_succeeds() {
        Order order = orderWithStatus(OrderStatus.PLACED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.updateStatus(1L, OrderStatus.PREPARING);

        assertThat(response.getStatus()).isEqualTo(OrderStatus.PREPARING);
    }

    @Test
    void updateStatus_preparingToReady_succeeds() {
        Order order = orderWithStatus(OrderStatus.PREPARING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.updateStatus(1L, OrderStatus.READY);

        assertThat(response.getStatus()).isEqualTo(OrderStatus.READY);
    }

    @Test
    void updateStatus_readyToCompleted_succeeds() {
        Order order = orderWithStatus(OrderStatus.READY);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.updateStatus(1L, OrderStatus.COMPLETED);

        assertThat(response.getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void updateStatus_skippingAStep_throws400() {
        Order order = orderWithStatus(OrderStatus.PLACED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus(1L, OrderStatus.READY))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void updateStatus_movingBackward_throws400() {
        Order order = orderWithStatus(OrderStatus.READY);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus(1L, OrderStatus.PLACED))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");
    }

    @Test
    void updateStatus_fromCompleted_isTerminal_throws400() {
        Order order = orderWithStatus(OrderStatus.COMPLETED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus(1L, OrderStatus.COMPLETED))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");
    }
}
