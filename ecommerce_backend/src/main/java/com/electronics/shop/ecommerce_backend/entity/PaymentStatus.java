package com.electronics.shop.ecommerce_backend.entity;

public enum PaymentStatus {
    UNPAID,     // Chưa thanh toán
    PAID,       // Đã thanh toán
    REFUNDED    // Đã hoàn tiền (nếu hủy đơn)
}
