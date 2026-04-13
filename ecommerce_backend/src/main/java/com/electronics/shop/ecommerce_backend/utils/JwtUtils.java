package com.electronics.shop.ecommerce_backend.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import com.electronics.shop.ecommerce_backend.entity.User;

@Component
public class JwtUtils {
    // Chìa khóa bí mật (Trong thực tế nên để ở application.properties)
    private final String SECRET_KEY = "day-la-chuoi-bi-mat-sieu-cap-vip-pro-123456";
    private final long EXPIRATION_TIME = 86400000; // 1 ngày (tính bằng ms)

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    // Hàm tạo Token từ username
    // Trong JwtUtils.java
    public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("userId", user.getId()) // <--- Nhét ID vào đây
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    // Thêm hàm này vào JwtUtils.java
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // Thêm hàm lấy ID ra từ Token
    public Long extractUserId(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("userId", Long.class); // <--- Lấy ID ra kiểu Long
    }
}
