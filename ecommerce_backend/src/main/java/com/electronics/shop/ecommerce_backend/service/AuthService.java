
package com.electronics.shop.ecommerce_backend.service;

import com.electronics.shop.ecommerce_backend.dto.request.LoginRequest;
import com.electronics.shop.ecommerce_backend.dto.request.RegisterRequest;
import com.electronics.shop.ecommerce_backend.entity.User;
import com.electronics.shop.ecommerce_backend.exception.custom.UnauthorizedException;
import com.electronics.shop.ecommerce_backend.repository.UserRepository;
import com.electronics.shop.ecommerce_backend.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.electronics.shop.ecommerce_backend.dto.response.AuthResponse;


@Service
//@RequiredArgsConstructor // Nó s? t? t?o Constructor ?? truy?n userRepository và passwordEncoder vào
public class AuthService {

    private final UserRepository userRepository; // B?t bu?c ph?i có final
    private final PasswordEncoder passwordEncoder; // B?t bu?c ph?i có final
    private final JwtUtils jwtUtils;
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    public String register(RegisterRequest request) {
        // Ki?m tra trùng username
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return "username đã tồn tại";
        }

        // T?o user m?i t? request
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Mã hóa
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        userRepository.save(user);
        return "Đăng ký thành công!";
    }

    public AuthResponse login(LoginRequest request) { // Đổi kiểu trả về thành AuthResponse
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));



        // Trong AuthService.java, hàm login:
        if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // Truyền nguyên object user vào để JwtUtils lấy được ID
            String token = jwtUtils.generateToken(user);
            return new AuthResponse(token, user.getUsername(),user.getAddress()); // Trả về token và thông tin người dùng
        }
        throw new UnauthorizedException("Mật khẩu không chính xác!"); // mã lỗi 401 Unauthorized
    }
}