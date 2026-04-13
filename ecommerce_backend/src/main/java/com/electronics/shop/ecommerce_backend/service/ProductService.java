package com.electronics.shop.ecommerce_backend.service;

import com.electronics.shop.ecommerce_backend.dto.request.ProductRequest;
import com.electronics.shop.ecommerce_backend.dto.response.ProductResponse;
import com.electronics.shop.ecommerce_backend.entity.Product;
import com.electronics.shop.ecommerce_backend.entity.Tag;
import com.electronics.shop.ecommerce_backend.entity.User;
import com.electronics.shop.ecommerce_backend.exception.custom.AccessDeniedException;
import com.electronics.shop.ecommerce_backend.exception.custom.ResourceNotFoundException;
import com.electronics.shop.ecommerce_backend.exception.custom.UnauthorizedException;
import com.electronics.shop.ecommerce_backend.repository.ProductRepository;
import com.electronics.shop.ecommerce_backend.repository.TagRepository;
import com.electronics.shop.ecommerce_backend.repository.UserRepository;
import com.electronics.shop.ecommerce_backend.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    public ProductService(ProductRepository productRepository,
                          UserRepository userRepository,
                          TagRepository tagRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
    }

    // 1. LẤY DANH SÁCH (Công khai)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // 1b. TÌM KIẾM (Công khai)
    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // 1c. LỌC THEO NGƯỜI BÁN (Công khai)
    public List<ProductResponse> getBySeller(Long sellerId) {
        return productRepository.findBySellerId(sellerId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // 1d. LỌC THEO TAG (Công khai)
    public List<ProductResponse> getByTag(Long tagId) {
        return productRepository.findByTags_Id(tagId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // 2. XEM CHI TIẾT (Công khai)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + id));
        return mapToResponse(product);
    }

    // 3. TẠO MỚI (Cần Token + Gắn Tag)
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new UnauthorizedException("Bạn cần đăng nhập trước khi đăng sản phẩm.");
        }
        User seller = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User không tồn tại"));

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());
        product.setSeller(seller);

        // Xử lý gắn Tag
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(request.getTagIds());
            product.setTags(new HashSet<>(tags));
        }

        return mapToResponse(productRepository.save(product));
    }

    // 4. CẬP NHẬT (Chính chủ + Gắn Tag mới)
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại"));

        // Kiểm tra quyền sở hữu
        validateOwnership(product);

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());

        // Cập nhật lại danh sách Tag
        if (request.getTagIds() != null) {
            List<Tag> tags = tagRepository.findAllById(request.getTagIds());
            product.setTags(new HashSet<>(tags));
        }

        return mapToResponse(productRepository.save(product));
    }

    // 5. XÓA (Chính chủ)
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại"));

        validateOwnership(product);
        productRepository.delete(product);
    }

    // --- CÁC HÀM HỖ TRỢ (PRIVATE HELPERS) ---

    // Hàm kiểm tra xem người đang đăng nhập có phải chủ shop không
    private void validateOwnership(Product product) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!product.getSeller().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Bạn không có quyền thực hiện thao tác này trên sản phẩm của người khác!");
        }
    }

    // Hàm chuyển đổi Entity sang DTO Response
    private ProductResponse mapToResponse(Product product) {
        ProductResponse res = new ProductResponse();
        res.setId(product.getId());
        res.setName(product.getName());
        res.setDescription(product.getDescription());
        res.setPrice(product.getPrice());
        res.setStockQuantity(product.getStockQuantity());
        res.setImageUrl(product.getImageUrl());
        res.setCreatedAt(product.getCreatedAt());
        res.setSellerId(product.getSeller().getId());
        res.setSellerNickname(product.getSeller().getNickname());


        // Chuyển Set<Tag> thành Set<String> tên tag
        if (product.getTags() != null) {
            res.setTags(product.getTags().stream()
                    .map(Tag::getTagName)
                    .collect(Collectors.toSet()));
        }
        return res;
    }

}