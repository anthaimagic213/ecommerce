package com.electronics.shop.ecommerce_backend.repository;

import com.electronics.shop.ecommerce_backend.entity.Order;
import com.electronics.shop.ecommerce_backend.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrder(Order order);
}