package com.electronics.shop.ecommerce_backend.dto.request;

import java.util.List;

public class OrderRequest {
    private String shippingAddress;
    private List<OrderItemRequest> items;
    private String paymentMethod;    // Thêm trường này: "COD" hoặc "BANK_TRANSFER"
    private String transactionProof; // Thêm trường này: Link ảnh (nếu có)

    public OrderRequest() {}

    // --- Getters & Setters ---
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public List<OrderItemRequest> getItems() { return items; }
    public void setItems(List<OrderItemRequest> items) { this.items = items; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionProof() { return transactionProof; }
    public void setTransactionProof(String transactionProof) { this.transactionProof = transactionProof; }
}