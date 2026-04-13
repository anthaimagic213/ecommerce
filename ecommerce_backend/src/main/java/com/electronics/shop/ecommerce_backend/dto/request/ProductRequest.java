package com.electronics.shop.ecommerce_backend.dto.request;

import com.electronics.shop.ecommerce_backend.entity.Tag;
import com.electronics.shop.ecommerce_backend.entity.User;
import lombok.Data;

import java.util.Set;

@Data
public class ProductRequest {
    private String name;
    private String description;
    private Double price;
    private Integer stockQuantity;
    private String imageUrl;
    private Set<Long> tagIds;
    // Lưu ý: KHÔNG có sellerId ở đây để tránh bị ghi đè trái phép


    public void setName(String name) {
        this.name = (name != null) ? name.trim() : null;
    }
    public String getName() {
        return name;
    }
    public void setDescription(String description) {
        this.description = (description != null) ? description.trim() : null;
    }
    public String getDescription() {
        return description;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = (imageUrl != null) ? imageUrl.trim() : null;
    }
    public String getImageUrl() {
        return imageUrl;
    }
    public void setPrice(Double price) {
        this.price = (price != null && price >= 0) ? price : 0.0;
    }
    public Double getPrice() {
        return price;
    }
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = (stockQuantity != null && stockQuantity >= 0) ? stockQuantity : 0;
    }
    public Integer getStockQuantity() {
        return stockQuantity;
    }
    public void setTagIds(Set<Long> tagIds) {
        this.tagIds = tagIds;
    }
    public Set<Long> getTagIds() {
        return tagIds;
    }
}