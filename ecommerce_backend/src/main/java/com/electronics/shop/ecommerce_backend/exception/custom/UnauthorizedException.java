package com.electronics.shop.ecommerce_backend.exception.custom;
// Exception này sẽ được ném ra khi người dùng cố gắng truy cập vào
// tài nguyên mà họ không có quyền truy cập (ví dụ: không cung cấp token hợp lệ hoặc token đã hết hạn).


public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
