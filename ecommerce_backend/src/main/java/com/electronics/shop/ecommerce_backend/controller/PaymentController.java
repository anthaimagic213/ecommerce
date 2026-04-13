package com.electronics.shop.ecommerce_backend.controller;

import com.electronics.shop.ecommerce_backend.dto.response.PaymentResponse;
import com.electronics.shop.ecommerce_backend.entity.Payment;
import com.electronics.shop.ecommerce_backend.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final OrderService orderService;

    public PaymentController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * XÁC NHẬN THANH TOÁN (Dành cho Người bán)
     * URL: PUT /api/payments/order/{orderId}/confirm
     */
    @PutMapping("/order/{orderId}/confirm")
    public ResponseEntity<PaymentResponse> confirmPayment(@PathVariable Long orderId) {
        Payment payment = orderService.confirmPayment(orderId);

        // Chuyển đổi Entity sang DTO để trả về
        PaymentResponse response = mapToResponse(payment);
        return ResponseEntity.ok(response);
    }

    /**
     * XEM CHI TIẾT THANH TOÁN CỦA MỘT ĐƠN HÀNG
     * URL: GET /api/payments/order/{orderId}
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentByOrder(@PathVariable Long orderId) {
        // Bạn có thể viết thêm hàm này trong OrderService hoặc PaymentService
        // Ở đây mình giả định lấy thông qua logic tương tự confirm
        Payment payment = orderService.getPaymentDetails(orderId);
        return ResponseEntity.ok(mapToResponse(payment));
    }

    //@PostMapping("/order/{orderId}/cancelled")


    // Hàm phụ để map dữ liệu (vì ko dùng ModelMapper hay Lombok)
    private PaymentResponse mapToResponse(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getMethod().name(),
                p.getStatus().name(),
                p.getAmount(),
                p.getTransactionProof(),
                p.getPaymentDate()
        );
    }
}
