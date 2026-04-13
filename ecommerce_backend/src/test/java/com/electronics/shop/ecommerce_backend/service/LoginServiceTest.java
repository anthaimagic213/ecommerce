package com.electronics.shop.ecommerce_backend.service;


import com.electronics.shop.ecommerce_backend.dto.request.LoginRequest;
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
public class LoginServiceTest {

        @Mock
        private UserRepository userRepository;

        @Mock
        private PasswordEncoder passwordEncoder;

        @Mock
        private JwtUtils jwtUtils;

        @InjectMocks
        private AuthService authService;

        private LoginRequest loginRequest;

        @BeforeEach
        public void setUp() {
            loginRequest = new LoginRequest();
            loginRequest.setUsername("anthai");
            loginRequest.setPassword("password123");
        }

        //Test login thành công
        @Test
        public void testLoginSuccess() {
            User user = new User();
            user.setUsername("anthai");
            user.setPassword("encodedPassword");
            user.setNickname("An Thai");
            user.setPhone("0123456789");
            user.setAddress("123 Main St");


            when(userRepository.findByUsername("anthai")).thenReturn(java.util.Optional.of(user));
            when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
            when(jwtUtils.generateToken(any(User.class))).thenReturn("mockedJwtToken");

            var response = authService.login(loginRequest);

            assertNotNull(response);
            assertEquals("mockedJwtToken", response.getToken());
        }
}
