package com.electronics.shop.ecommerce_backend.exception;

import com.electronics.shop.ecommerce_backend.dto.response.ErrorResponse;
import com.electronics.shop.ecommerce_backend.exception.custom.AccessDeniedException;
import com.electronics.shop.ecommerce_backend.exception.custom.ResourceNotFoundException;
import com.electronics.shop.ecommerce_backend.exception.custom.UnauthorizedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. Lỗi 401: Sai thông tin đăng nhập
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    // 2. Lỗi 403: Có đăng nhập nhưng không có quyền (Xóa nhầm đồ)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // 3. Lỗi 404: Không tìm thấy tài nguyên
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // 3b. Lỗi 404: Sai URL/không tìm thấy handler
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex) {
        log.warn("No handler for path: {}", ex.getResourcePath());
        return buildResponse(HttpStatus.NOT_FOUND, "Không tìm thấy đường dẫn: " + ex.getResourcePath());
    }

    // 4. Lỗi 500: Các lỗi kỹ thuật khác
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Unhandled exception", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống! Vui lòng thử lại sau.");
    }

    // Hàm dùng chung để tạo Response cho gọn code
    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message) {
        ErrorResponse error = new ErrorResponse(
                status.value(),
                message,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(error, status);
    }
}