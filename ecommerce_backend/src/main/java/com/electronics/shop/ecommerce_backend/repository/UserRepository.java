package com.electronics.shop.ecommerce_backend.repository;

import com.electronics.shop.ecommerce_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username); // Tìm user theo tên đăng nhập
    //Optional<User> findByEmail(String email); // Tìm user theo email
    Optional<User> findByPhone(String phone); // Tìm user theo số điện thoại
}