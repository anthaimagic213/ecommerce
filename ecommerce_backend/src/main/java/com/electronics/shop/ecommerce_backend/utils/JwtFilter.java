package com.electronics.shop.ecommerce_backend.utils;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    public JwtFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Lấy Header Authorization
        String authHeader = request.getHeader("Authorization");

        // 2. Kiểm tra định dạng Bearer Token
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                // 3. Giải mã lấy Username (để kiểm tra hợp lệ) và UserId (để làm định danh)
                String username = jwtUtils.extractUsername(token);
                Long userId = jwtUtils.extractUserId(token);

                // Nếu Token có data và chưa có ai đăng nhập trong hệ thống (SecurityContext)
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // Tạo danh sách quyền hạn mặc định (Vì bạn không phân Role phức tạp)
                    List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));

                    // QUAN TRỌNG: Nhét userId vào vị trí Principal thay vì username
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userId, // <--- Sau này SecurityUtils sẽ lấy cái này ra
                            null,
                            authorities
                    );

                    // Gắn thêm chi tiết request (IP, Session...)
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 4. Xác nhận danh tính thành công - Nhét vào "túi thần kỳ"
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    System.out.println("--- JwtFilter: Đã xác thực User ID " + userId + " thành công ---");
                }
            } catch (Exception e) {
                // Nếu có lỗi (hết hạn, sai key...), xóa sạch dấu vết để SecurityConfig chặn lại ở bước sau
                SecurityContextHolder.clearContext();
                System.out.println("--- JwtFilter Error: " + e.getMessage() + " ---");
            }
        }

        // Cho phép Request đi tiếp đến các Filter tiếp theo hoặc Controller
        filterChain.doFilter(request, response);
    }
}