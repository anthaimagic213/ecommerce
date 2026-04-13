package com.electronics.shop.ecommerce_backend.entity;

public enum OrderStatus {
    PENDING,    // Đang chờ xử lý
    CONFIRMED,  // Đã xác nhận
    SHIPPING,   // Đang giao hàng
    DELIVERED,  // Đã giao thành công
    CANCELLED   // Đã hủy
}