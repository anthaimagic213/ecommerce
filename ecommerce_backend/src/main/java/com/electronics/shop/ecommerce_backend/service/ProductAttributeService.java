package com.electronics.shop.ecommerce_backend.service;

import com.electronics.shop.ecommerce_backend.dto.request.AttributeRequest;
import com.electronics.shop.ecommerce_backend.dto.response.ProductAttributeResponse;
import com.electronics.shop.ecommerce_backend.entity.Product;
import com.electronics.shop.ecommerce_backend.entity.ProductAttribute;
import com.electronics.shop.ecommerce_backend.repository.ProductAttributeRepository;
import com.electronics.shop.ecommerce_backend.repository.ProductRepository;
import com.electronics.shop.ecommerce_backend.utils.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service

public class ProductAttributeService {
    private final ProductAttributeRepository attributeRepository;
    private final ProductRepository productRepository;

    public ProductAttributeService(ProductAttributeRepository attributeRepository, ProductRepository productRepository) {
        this.attributeRepository = attributeRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public void addAttributes(Long productId, List<AttributeRequest> requests) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        // Kiểm tra chính chủ
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!product.getSeller().getId().equals(currentUserId)) {
            throw new RuntimeException("Bạn không có quyền sửa sản phẩm này");
        }

        for (AttributeRequest req : requests) {
            ProductAttribute attr = new ProductAttribute();
            attr.setAttrName(req.getAttrName());
            attr.setAttrValue(req.getAttrValue());
            attr.setProduct(product);
            attributeRepository.save(attr);
        }
    }

    @Transactional
    public void deleteAttribute(Long attrId) {
        ProductAttribute attr = attributeRepository.findById(attrId)
                .orElseThrow(() -> new RuntimeException("Thuộc tính không tồn tại"));

        // Vẫn phải check chính chủ thông qua Product của Attribute đó
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!attr.getProduct().getSeller().getId().equals(currentUserId)) {
            throw new RuntimeException("Bạn không có quyền xóa!");
        }

        attributeRepository.delete(attr);
    }

    public List<ProductAttributeResponse> getAttributesByProductId(Long productId) {
        return attributeRepository.findByProduct_Id(productId).stream()
                .map(attr -> new ProductAttributeResponse(
                        attr.getId(),
                        attr.getAttrName(),
                        attr.getAttrValue()))
                .collect(Collectors.toList());
    }
}