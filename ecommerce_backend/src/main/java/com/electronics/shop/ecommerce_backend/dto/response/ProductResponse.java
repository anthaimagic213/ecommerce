package com.electronics.shop.ecommerce_backend.dto.response;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer stockQuantity;
    private String imageUrl;
    private LocalDateTime createdAt;
    private String sellerNickname; // Chỉ trả về nickname cho thân thiện
    private Long sellerId;
    private Set<String> tags;

    public void setName(String name) {
        this.name = (name != null) ? name.trim() : null;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public void setDescription(String description) {
        this.description = (description != null) ? description.trim() : null;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = (imageUrl != null) ? imageUrl.trim() : null;
    }
    public void setPrice(Double price) {
        this.price = (price != null && price >= 0) ? price : 0.0;
    }
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = (stockQuantity != null && stockQuantity >= 0) ? stockQuantity : 0;
    }
    public void setSellerNickname(String sellerNickname) {
        this.sellerNickname = (sellerNickname != null) ? sellerNickname.trim() : null;
    }
    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }
    public void setTags(Set<String> tags) {
        this.tags = tags;
    }
    public Long getId() {
        return id;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


}