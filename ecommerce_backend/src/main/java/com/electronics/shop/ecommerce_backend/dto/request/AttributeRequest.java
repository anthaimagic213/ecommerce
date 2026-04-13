package com.electronics.shop.ecommerce_backend.dto.request;




public class AttributeRequest {
    private String attrName;
    private String attrValue;


    public void setAttrName(String attrName) {
        this.attrName = attrName;
    }
    public String getAttrName() {
        return attrName;
    }
    public void setAttrValue(String attrValue) {
        this.attrValue = attrValue;
    }
    public String getAttrValue() {
        return attrValue;
    }
}
