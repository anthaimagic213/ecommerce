package com.electronics.shop.ecommerce_backend.controller;

import com.electronics.shop.ecommerce_backend.dto.request.ProductRequest;
import com.electronics.shop.ecommerce_backend.dto.response.ProductResponse;
import com.electronics.shop.ecommerce_backend.dto.response.ProductUploadResponse;
import com.electronics.shop.ecommerce_backend.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:3000") // Cho phép ông hàng xóm port 3000 sang chơi

public class ProductController {

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads";
    private static final String IMAGE_URL_PREFIX = "http://localhost:8080/uploads/";

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 1. Lấy tất cả sản phẩm (Ai cũng xem được)
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAll() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // 2. Xem chi tiết sản phẩm (Ai cũng xem được)
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // 3. Đăng sản phẩm mới (Cần Token)
    @PostMapping
    public ResponseEntity<ProductResponse> create(@RequestBody ProductRequest request) {
        return new ResponseEntity<>(productService.createProduct(request), HttpStatus.CREATED);
    }

    // 4. Cập nhật sản phẩm (Cần Token + Phải là chủ shop)
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    // 5. Xóa sản phẩm (Cần Token + Phải là chủ shop)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("Đã xóa sản phẩm thành công!");
    }

    // 1b. Tìm kiếm theo tên (Công khai)
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }

    // 1c. Lọc theo người bán (Công khai)
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ProductResponse>> getBySeller(@PathVariable Long sellerId) {
        return ResponseEntity.ok(productService.getBySeller(sellerId));
    }

    // 1d. Lọc theo tag (Công khai)
    @GetMapping("/tag/{tagId}")
    public ResponseEntity<List<ProductResponse>> getByTag(@PathVariable Long tagId) {
        return ResponseEntity.ok(productService.getByTag(tagId));
    }
    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductUploadResponse> addProduct(
            @RequestPart("product") String productJson,
            @RequestPart("image") MultipartFile image
    ) throws IOException {

        // 1. Giải mã JSON
        ObjectMapper objectMapper = new ObjectMapper();
        // Đăng ký module này nếu bạn dùng Java 8 Date/Time, nếu không cứ để mặc định
        ProductRequest productRequest = objectMapper.readValue(productJson, ProductRequest.class);

        if (image.isEmpty()) {
            throw new IllegalArgumentException("Ảnh không được để trống!");
        }

        // 2. Xử lý tên file và lưu file
        String originalFileName = image.getOriginalFilename();
        String fileName = UUID.randomUUID().toString() + "_" + StringUtils.cleanPath(originalFileName);

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        try (var inputStream = image.getInputStream()) {
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        // 3. Gán URL ảnh và lưu vào DB
        String imageUrl = IMAGE_URL_PREFIX + fileName;
        productRequest.setImageUrl(imageUrl);

        // Gọi service để tạo sản phẩm
        ProductResponse createdProduct = productService.createProduct(productRequest);

        // 4. Tạo Response (Bây giờ đã khớp 7 tham số)
        ProductUploadResponse response = new ProductUploadResponse(
                "Đăng sản phẩm thành công!",
                createdProduct,
                originalFileName,
                fileName,
                image.getSize(),
                image.getContentType(),
                imageUrl
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}