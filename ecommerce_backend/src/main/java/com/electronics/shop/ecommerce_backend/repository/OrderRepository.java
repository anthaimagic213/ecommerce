package com.electronics.shop.ecommerce_backend.repository;

import com.electronics.shop.ecommerce_backend.entity.Order;
import com.electronics.shop.ecommerce_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Tìm tất cả đơn hàng của một User, sắp xếp theo thời gian mới nhất
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    // Câu lệnh này tìm tất cả Order (o) có OrderItem (oi) mà sản phẩm (p) thuộc về Seller (sellerId)
    @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi JOIN oi.product p WHERE p.seller.id = :sellerId ORDER BY o.id DESC")
    List<Order> findOrdersBySellerId(@Param("sellerId") Long sellerId);
}