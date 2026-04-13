package com.electronics.shop.ecommerce_backend.service;


import com.electronics.shop.ecommerce_backend.dto.request.RegisterRequest;
import com.electronics.shop.ecommerce_backend.entity.User;
import com.electronics.shop.ecommerce_backend.repository.UserRepository;
import com.electronics.shop.ecommerce_backend.utils.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthService authService; // Test class AuthService của bạn

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        // Khởi tạo RegisterRequest theo đúng tên DTO trong ảnh của bạn
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("haidang2026");
        registerRequest.setPassword("password123");
        registerRequest.setNickname("Hai Dang");
        registerRequest.setPhone("0123456789");
        registerRequest.setAddress("Hanoi");

    }

    /**
     * TEST: Đăng ký thành công
     */
    @Test
    void register_Success() {
        when(userRepository.findByUsername(registerRequest.getUsername())).thenReturn(java.util.Optional.empty());
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("hashed_password");

        String result = authService.register(registerRequest);

        assertEquals("Đăng ký thành công!", result);

        // Bắt user được lưu để kiểm tra dữ liệu đã được gán/encode đúng
        var userCaptor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());

        User saved = userCaptor.getValue();
        assertEquals("haidang2026", saved.getUsername());
        assertEquals("hashed_password", saved.getPassword());
        assertEquals("Hai Dang", saved.getNickname());
        assertEquals("0123456789", saved.getPhone());
        assertEquals("Hanoi", saved.getAddress());
    }

    /**
     * TEST: Đăng ký thất bại do trùng Username
     */
    @Test
    void register_Fail_UserExists() {
        when(userRepository.findByUsername(registerRequest.getUsername())).thenReturn(java.util.Optional.of(new User()));

        String result = authService.register(registerRequest);

        assertEquals("username đã tồn tại", result);
        verify(userRepository, never()).save(any(User.class));
    }
}
