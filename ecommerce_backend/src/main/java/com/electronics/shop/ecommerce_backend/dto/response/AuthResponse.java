package com.electronics.shop.ecommerce_backend.dto.response;

public class AuthResponse {
    private String token;
    private String username;
    private String address;



    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public AuthResponse(String token, String username, String address) {
        this.token = token;
        this.username = username;
        this.address = address;
    }


}
