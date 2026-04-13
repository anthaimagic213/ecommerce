package com.electronics.shop.ecommerce_backend.controller;

import com.electronics.shop.ecommerce_backend.dto.request.AttributeRequest;
import com.electronics.shop.ecommerce_backend.dto.response.ProductAttributeResponse;
import com.electronics.shop.ecommerce_backend.service.ProductAttributeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/attributes")

public class ProductAttributeController {

    private final ProductAttributeService attributeService;
    public ProductAttributeController(ProductAttributeService attributeService) {
        this.attributeService = attributeService;
    }
    // --- DÀNH CHO NGƯỜI MUA (Lazy Loading) ---

    /**
     * Lấy danh sách thông số kỹ thuật khi khách hàng nhấn vào "Xem chi tiết"
     * URL: GET /api/products/1/attributes
     */
    @GetMapping
    public ResponseEntity<List<ProductAttributeResponse>> getAttributes(@PathVariable Long productId) {
        List<ProductAttributeResponse> response = attributeService.getAttributesByProductId(productId);
        return ResponseEntity.ok(response);
    }

    // --- DÀNH CHO NGƯỜI BÁN (Quản lý kho hàng) ---

    /**
     * Thêm mới danh sách thuộc tính cho sản phẩm (Cần Token & Phải là chủ shop)
     * URL: POST /api/products/1/attributes
     */
    @PostMapping
    public ResponseEntity<String> addAttributes(
            @PathVariable Long productId,
            @RequestBody List<AttributeRequest> requests) {
        attributeService.addAttributes(productId, requests);
        return new ResponseEntity<>("Đã cập nhật thông số kỹ thuật thành công!", HttpStatus.CREATED);
    }

    /**
     * Xóa một thuộc tính cụ thể của sản phẩm (Cần Token & Phải là chủ shop)
     * URL: DELETE /api/products/1/attributes/10
     */
    @DeleteMapping("/{attrId}")
    public ResponseEntity<String> deleteAttribute(
            @PathVariable Long productId, // Dùng để kiểm tra logic sở hữu nếu cần
            @PathVariable Long attrId) {
        attributeService.deleteAttribute(attrId);
        return ResponseEntity.ok("Đã xóa thông số này khỏi sản phẩm!");
    }
}