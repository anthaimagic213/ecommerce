package com.electronics.shop.ecommerce_backend.dto.response;

import java.time.LocalDateTime;

public class PaymentResponse {
    private Long id;
    private String method;
    private String status;
    private Double amount;
    private String transactionProof;
    private LocalDateTime paymentDate;

    public PaymentResponse() {}

    public PaymentResponse(Long id, String method, String status, Double amount, String transactionProof, LocalDateTime paymentDate) {
        this.id = id;
        this.method = method;
        this.status = status;
        this.amount = amount;
        this.transactionProof = transactionProof;
        this.paymentDate = paymentDate;
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getTransactionProof() { return transactionProof; }
    public void setTransactionProof(String transactionProof) { this.transactionProof = transactionProof; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
}