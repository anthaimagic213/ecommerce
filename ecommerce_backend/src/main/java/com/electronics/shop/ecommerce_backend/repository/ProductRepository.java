package com.electronics.shop.ecommerce_backend.repository;

import com.electronics.shop.ecommerce_backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Tìm danh sách sản phẩm theo người bán (dùng cho trang cá nhân của shop)
    List<Product> findBySellerId(Long sellerId);

    // Tìm kiếm sản phẩm theo tên (không phân biệt hoa thường)
    List<Product> findByNameContainingIgnoreCase(String name);

    // Tìm sản phẩm theo thẻ (tag)
    List<Product> findByTags_Id(Long tagId);


}