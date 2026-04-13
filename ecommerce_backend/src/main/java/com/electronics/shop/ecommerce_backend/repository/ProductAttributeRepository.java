package com.electronics.shop.ecommerce_backend.repository;

import com.electronics.shop.ecommerce_backend.entity.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {
    // Thêm dấu gạch dưới _ để chỉ định: Tìm vào thuộc tính product, rồi lấy id của nó
    List<ProductAttribute> findByProduct_Id(Long productId);
}