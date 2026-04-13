package com.electronics.shop.ecommerce_backend.dto.response;


public class ProductAttributeResponse {
    private Long id;
    private String attrName;
    private String attrValue;

    // Phải có Constructor này để Service map dữ liệu
    public ProductAttributeResponse(Long id, String attrName, String attrValue) {
        this.id = id;
        this.attrName = attrName;
        this.attrValue = attrValue;
    }

    // JACKSON CẦN NHỮNG HÀM NÀY ĐỂ TẠO JSON
    public Long getId() { return id; }
    public String getAttrName() { return attrName; }
    public String getAttrValue() { return attrValue; }

    public void setId(Long id) { this.id = id; }
    public void setAttrName(String attrName) { this.attrName = attrName; }
    public void setAttrValue(String attrValue) { this.attrValue = attrValue; }
}