package com.electronics.shop.ecommerce_backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_attributes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductAttribute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attr_name")
    private String attrName; // Ví dụ: "RAM"

    @Column(name = "attr_value")
    private String attrValue; // Ví dụ: "16GB"

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    public void setId(Long id) {
        this.id = id;
    }
    public Long getId() {
        return id;
    }
    public void setAttrName(String attrName) {
        this.attrName = (attrName != null) ? attrName.trim() : null;
    }
    public String getAttrName() {
        return attrName;
    }
    public void setAttrValue(String attrValue) {
        this.attrValue = (attrValue != null) ? attrValue.trim() : null;
    }
    public String getAttrValue() {
        return attrValue;
    }
    public void setProduct(Product product) {
        this.product = product;
    }
    public Product getProduct() {
        return product;
    }


}
