package com.electronics.shop.ecommerce_backend.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/me")
    public String getMyInfo() {
        // Thò tay vào "túi thần kỳ" lấy thông tin người dùng đang đăng nhập
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        return "Chào bạn! Hệ thống nhận diện bạn là: " + username;
    }
}