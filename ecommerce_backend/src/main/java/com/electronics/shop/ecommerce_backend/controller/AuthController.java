package com.electronics.shop.ecommerce_backend.controller;

import com.electronics.shop.ecommerce_backend.dto.request.LoginRequest;
import com.electronics.shop.ecommerce_backend.dto.request.RegisterRequest;
import com.electronics.shop.ecommerce_backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.electronics.shop.ecommerce_backend.dto.response.AuthResponse;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")

@CrossOrigin(origins = "http://localhost:3000") // Cho phép ông hàng xóm port 3000 sang chơi

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

}
