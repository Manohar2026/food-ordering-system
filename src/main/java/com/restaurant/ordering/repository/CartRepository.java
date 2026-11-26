package com.restaurant.ordering.repository;

import com.restaurant.ordering.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {
}
