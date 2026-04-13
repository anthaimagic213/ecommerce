package com.electronics.shop.ecommerce_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "products")
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Double price;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private User seller;

    @ManyToMany
    @JoinTable(
            name = "products_tag",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Thêm vào trong class Product
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductAttribute> attributes;

    public void setId(Long id) {
        this.id = id;
    }
    public Long getId() {
        return id;
    }


    public void setSeller(User seller) {
        this.seller = seller;
    }
    public User getSeller() {
        return seller;
    }
    public void setTags(Set<Tag> tags) {
        this.tags = tags;
    }
    public Set<Tag> getTags() {
        return tags;
    }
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
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}