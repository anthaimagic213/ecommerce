package com.electronics.shop.ecommerce_backend.controller;

import com.electronics.shop.ecommerce_backend.dto.request.OrderRequest;
import com.electronics.shop.ecommerce_backend.dto.request.StatusRequest;
import com.electronics.shop.ecommerce_backend.entity.Order;
import com.electronics.shop.ecommerce_backend.service.OrderService;
import com.electronics.shop.ecommerce_backend.utils.SecurityUtils;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody OrderRequest request) {
        Order newOrder = orderService.createOrder(request);
        return ResponseEntity.ok(newOrder);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(
            @PathVariable Long id,
            @RequestBody StatusRequest request) {
        Order updatedOrder = orderService.updateOrderStatus(id, request.getStatus());
        return ResponseEntity.ok(updatedOrder);
    }
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id) {
        Order cancelledOrder = orderService.cancelOrder(id);
        return ResponseEntity.ok(cancelledOrder);
    }

    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Order> placeOrder(
            @RequestPart("orderData") String orderJson,
            @RequestPart(value = "proofImage", required = false) MultipartFile proofImage
    ) throws IOException {

        ObjectMapper objectMapper = new ObjectMapper();
        OrderRequest request = objectMapper.readValue(orderJson, OrderRequest.class);

        // Xử lý lưu ảnh minh chứng nếu có gửi file lên
        if (proofImage != null && !proofImage.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + StringUtils.cleanPath(proofImage.getOriginalFilename());

            // Lưu vào đúng thư mục dự án của bạn
            Path path = Paths.get("src/main/resources/static/uploads/proofs/" + fileName);
            if (!Files.exists(path.getParent())) Files.createDirectories(path.getParent());
            Files.copy(proofImage.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

            // Gán link ảnh vào DTO để OrderService lưu vào bảng Payments
            request.setTransactionProof("http://localhost:8080/uploads/proofs/" + fileName);
        }

        // Gọi hàm createOrder đã có sẵn của bạn
        Order newOrder = orderService.createOrder(request);
        return ResponseEntity.ok(newOrder);
    }
    @GetMapping("/seller")
    public ResponseEntity<List<Order>> getOrdersForSeller() {
        Long currentId = SecurityUtils.getCurrentUserId();
        System.out.println(">>> ĐANG TRUY VẤN ĐƠN HÀNG CHO SELLER ID: " + currentId);

        List<Order> orders = orderService.getOrdersForSeller();
        return ResponseEntity.ok(orders);
    }
    @GetMapping("/my-orders")
    public ResponseEntity<List<Order>> getMyOrders() {
        // Gọi hàm getMyOrders đã có trong OrderService của bạn
        return ResponseEntity.ok(orderService.getMyOrders());
    }
}