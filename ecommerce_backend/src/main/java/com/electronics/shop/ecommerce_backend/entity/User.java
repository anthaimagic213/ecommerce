package com.electronics.shop.ecommerce_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(min = 3)
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank
    @Column(nullable = false)
    private String password;

    private String nickname;
    private String phone;
    private String address;

    // --- GETTER & SETTER THỦ CÔNG ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        // Luôn chuyển về chữ thường để tránh trùng lặp Admin và admin
        this.username = (username != null) ? username.toLowerCase().trim() : null;
    }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) {
        this.nickname = (nickname != null) ? nickname.trim() : null;
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}