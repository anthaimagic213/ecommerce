package com.electronics.shop.ecommerce_backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;



public class ProductUploadResponse {
    private String message;
    private ProductResponse product;
    private String originalFileName;
    private String normalizedFileName;
    private Long sizeInBytes;
    private String contentType;
    private String imageUrl;

    public ProductUploadResponse(String message, ProductResponse product, String originalFileName, String normalizedFileName, Long sizeInBytes, String contentType,String imageUrl) {
        this.message = message;
        this.product = product;
        this.originalFileName = originalFileName;
        this.normalizedFileName = normalizedFileName;
        this.sizeInBytes = sizeInBytes;
        this.contentType = contentType;
        this.imageUrl = imageUrl;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public String getImageUrl() {
        return imageUrl;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public ProductResponse getProduct() {
        return product;
    }
    public void setProduct(ProductResponse product) {
        this.product = product;
    }
    public String getOriginalFileName() {
        return originalFileName;
    }
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
    public String getNormalizedFileName() {
        return normalizedFileName;
    }
    public void setNormalizedFileName(String normalizedFileName) {
        this.normalizedFileName = normalizedFileName;
    }
    public Long getSizeInBytes() {
        return sizeInBytes;
    }
    public void setSizeInBytes(Long sizeInBytes) {
        this.sizeInBytes = sizeInBytes;
    }
    public String getContentType() {
        return contentType;
    }
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

}

