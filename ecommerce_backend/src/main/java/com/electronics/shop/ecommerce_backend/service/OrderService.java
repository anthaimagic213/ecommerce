package com.electronics.shop.ecommerce_backend.service;

import com.electronics.shop.ecommerce_backend.dto.request.OrderItemRequest;
import com.electronics.shop.ecommerce_backend.dto.request.OrderRequest;
import com.electronics.shop.ecommerce_backend.entity.*;
import com.electronics.shop.ecommerce_backend.repository.*;
import com.electronics.shop.ecommerce_backend.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository,
                        PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    /**
     * 1. TẠO ĐƠN HÀNG & THANH TOÁN (Buyer gọi)
     */
    @Transactional
    public Order createOrder(OrderRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User buyer = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người mua!"));

        Order order = new Order();
        order.setUser(buyer);
        order.setShippingAddress(request.getShippingAddress());
        order.setStatus(OrderStatus.PENDING);

        double totalAmount = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm ID " + itemReq.getProductId() + " không tồn tại!"));

            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException("Sản phẩm '" + product.getName() + "' không đủ hàng!");
            }

            // Trừ kho
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            // Tạo OrderItem
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItems.add(orderItem);
            totalAmount += (product.getPrice() * itemReq.getQuantity());
        }

        order.setStatus(OrderStatus.PENDING); // Đơn hàng mới luôn là PENDING
        order.setTotalPrice(totalAmount);
        order.setOrderItems(orderItems);
        Order savedOrder = orderRepository.save(order);

        // Khởi tạo Payment khớp 100% với Enum của bạn
        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setAmount(totalAmount);

        // Luôn để UNPAID vì Seller chưa bấm xác nhận "Confirm Payment"
        payment.setStatus(PaymentStatus.UNPAID);

        payment.setMethod(PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase()));
        payment.setTransactionProof(request.getTransactionProof()); // Link ảnh vừa lưu ở Controller

        paymentRepository.save(payment);


        return savedOrder;
    }

    /**
     * 2. CẬP NHẬT TRẠNG THÁI ĐƠN HÀNG (Phân quyền Buyer/Seller)
     */
    @Transactional
    public Order updateOrderStatus(Long orderId, String newStatusStr) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        Long currentUserId = SecurityUtils.getCurrentUserId();
        OrderStatus newStatus = OrderStatus.valueOf(newStatusStr.toUpperCase());

        Long sellerId = order.getOrderItems().get(0).getProduct().getSeller().getId();
        Long buyerId = order.getUser().getId();

        if (currentUserId.equals(sellerId)) {
            if (newStatus == OrderStatus.DELIVERED) {
                throw new RuntimeException("Người bán không được tự xác nhận 'Đã nhận hàng'!");
            }
        } else if (currentUserId.equals(buyerId)) {
            if (newStatus != OrderStatus.DELIVERED && newStatus != OrderStatus.CANCELLED) {
                throw new RuntimeException("Người mua chỉ được xác nhận Đã nhận hàng hoặc Hủy đơn!");
            }
        } else {
            throw new RuntimeException("Bạn không liên quan đến đơn hàng này!");
        }

        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    /**
     * 3. XÁC NHẬN ĐÃ NHẬN TIỀN (Seller gọi)
     */
    @Transactional
    public Payment confirmPayment(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        Long currentUserId = SecurityUtils.getCurrentUserId();
        Long sellerId = order.getOrderItems().get(0).getProduct().getSeller().getId();

        if (!currentUserId.equals(sellerId)) {
            throw new RuntimeException("Chỉ chủ shop mới được xác nhận thanh toán!");
        }

        Payment payment = paymentRepository.findByOrder(order)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin thanh toán!"));

        payment.setStatus(PaymentStatus.PAID);
        payment.setPaymentDate(LocalDateTime.now());

        // Tiền về thì tự động xác nhận đơn hàng luôn
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }

    /**
     * 4. LẤY CHI TIẾT THANH TOÁN
     */
    public Payment getPaymentDetails(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
        return paymentRepository.findByOrder(order)
                .orElseThrow(() -> new RuntimeException("Chưa có thông tin thanh toán cho đơn này"));
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        // 1. Kiểm tra quyền: Chỉ Người mua hoặc Người bán của đơn này mới được hủy
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Long buyerId = order.getUser().getId();
        Long sellerId = order.getOrderItems().get(0).getProduct().getSeller().getId();

        if (!currentUserId.equals(buyerId) && !currentUserId.equals(sellerId)) {
            throw new RuntimeException("Bạn không có quyền hủy đơn hàng này!");
        }

        // 2. Kiểm tra trạng thái đơn hàng: Chỉ cho phép hủy nếu chưa giao hàng
        if (order.getStatus() == OrderStatus.SHIPPING || order.getStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException("Đơn hàng đang giao hoặc đã giao thành công, không thể hủy!");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new RuntimeException("Đơn hàng này đã được hủy trước đó rồi.");
        }

        // 3. LOGIC QUAN TRỌNG: HOÀN KHO
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            // Cộng lại số lượng khách đã đặt vào kho
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        // 4. Cập nhật trạng thái đơn hàng
        order.setStatus(OrderStatus.CANCELLED);

        // (Tùy chọn) Cập nhật trạng thái thanh toán nếu đã trả tiền
        Payment payment = paymentRepository.findByOrder(order).orElse(null);
        if (payment != null && payment.getStatus() == PaymentStatus.PAID) {
            payment.setStatus(PaymentStatus.REFUNDED); // Đánh dấu là cần hoàn tiền
            paymentRepository.save(payment);
        }

        return orderRepository.save(order);
    }

    public List<Order> getMyOrders() {
        Long userId = SecurityUtils.getCurrentUserId();
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * LẤY DANH SÁCH ĐƠN HÀNG DÀNH RIÊNG CHO CHỦ SHOP (SELLER)
     */
    public List<Order> getOrdersForSeller() {
        // Lấy ID của Seller đang đăng nhập từ Token
        Long currentSellerId = SecurityUtils.getCurrentUserId();

        // Gọi Repository để lấy đúng các đơn hàng của mình
        return orderRepository.findOrdersBySellerId(currentSellerId);
    }
}