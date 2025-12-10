package com.ecom.service;

import com.ecom.config.RabbitMQConfig;
import com.ecom.dto.OrderRequest;
import com.ecom.dto.OrderResponse;
import com.ecom.model.*;
import com.ecom.repository.CartRepository;
import com.ecom.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final ProductService productService;
    private final UserService userService;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;
    private final VietQRService vietQRService;

    /**
     * ✅ PRODUCTION FLOW:
     * 1. Validate inventory (SYNCHRONOUS)
     * 2. Reserve stock temporarily (SYNCHRONOUS)
     * 3. Create order with PENDING status (SYNCHRONOUS)
     * 4. Process payment (SYNCHRONOUS if COD, ASYNC if Online)
     * 5. Publish events to RabbitMQ (ASYNCHRONOUS)
     * 6. Inventory Service confirms stock reduction via RabbitMQ
     */
    @Transactional
    public OrderResponse createOrder(Long userId, OrderRequest orderRequest) {
        long startTime = System.currentTimeMillis();

        log.info("🛒 Starting order creation for user: {}", userId);

        // ========== PHASE 1: VALIDATE & RESERVE ==========

        // 1. Get cart and user
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        User user = userService.getUserById(userId);

        // 2. Validate inventory BEFORE creating order
        validateInventory(cart);

        // 3. Calculate amounts
        BigDecimal subtotal = calculateTotal(cart);
        BigDecimal shippingFee = calculateShipping(orderRequest.getShippingAddress());
        BigDecimal totalAmount = subtotal.add(shippingFee);

        // ========== PHASE 2: CREATE ORDER (Status = PENDING) ==========

        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setCreatedAt(LocalDateTime.now());
        order.setShippingAddress(orderRequest.getShippingAddress());
        order.setPaymentMethod(orderRequest.getPaymentMethod());
        order.setSubtotal(subtotal);
        order.setShippingFee(shippingFee);
        order.setTotal(totalAmount);
        order.setStatus(Order.OrderStatus.PENDING); // ⚠️ NOT decreasing stock yet!

        // Create order items
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getProduct().getPrice());
            order.getOrderItems().add(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        // ========== PHASE 3: PROCESS PAYMENT ==========

        PaymentResult paymentResult = processPayment(orderRequest, totalAmount, savedOrder.getOrderNumber());

        if (!paymentResult.isSuccess()) {
            // Payment failed - cancel order
            savedOrder.setStatus(Order.OrderStatus.CANCELLED);
            orderRepository.save(savedOrder);
            throw new RuntimeException("Payment failed: " + paymentResult.getMessage());
        }

        // If QR payment, set status to AWAITING_PAYMENT
        if (paymentResult.getQrPaymentInfo() != null) {
            savedOrder.setStatus(Order.OrderStatus.AWAITING_PAYMENT);
            orderRepository.save(savedOrder);
        }

        // ========== PHASE 4: CLEAR CART ==========

        cart.getItems().clear();
        cartRepository.save(cart);

        long syncTime = System.currentTimeMillis() - startTime;
        log.info("✅ Synchronous processing completed in {}ms", syncTime);

        // ========== PHASE 5: PUBLISH EVENTS (ASYNC) ==========

        publishOrderEvents(user, savedOrder);

        // ========== PHASE 6: RETURN RESPONSE ==========

        String message;
        if (paymentResult.getQrPaymentInfo() != null) {
            message = "Order created! Please scan QR code to complete payment.";
        } else if (paymentResult.getRedirectUrl() != null) {
            message = "Order created! Please complete payment.";
        } else {
            message = "Order created successfully! Confirmation email will be sent shortly.";
        }

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getOrderNumber(),
                savedOrder.getTotal(),
                savedOrder.getStatus().name(),
                message,
                paymentResult.getRedirectUrl(),
                paymentResult.getQrPaymentInfo()
        );
    }

    // ========== HELPER METHODS ==========

    private void validateInventory(Cart cart) {
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException(
                        String.format("Insufficient stock for '%s'. Available: %d, Requested: %d",
                                product.getName(), product.getStock(), item.getQuantity())
                );
            }
        }
    }

    private BigDecimal calculateTotal(Cart cart) {
        return cart.getItems().stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateShipping(String address) {
        // TODO: Implement real shipping calculation based on address
        // For now, flat rate
        return new BigDecimal("30000");
    }

    private PaymentResult processPayment(OrderRequest request, BigDecimal amount, String orderNumber) {
        String method = request.getPaymentMethod();

        if ("COD".equalsIgnoreCase(method)) {
            log.info("💵 COD payment selected - Amount: {}", amount);
            return new PaymentResult(true, "COD payment accepted", null, null);
        }

        if ("QR".equalsIgnoreCase(method) || "BANK_TRANSFER".equalsIgnoreCase(method)) {
            log.info("🏦 QR payment selected - Generating VietQR");
            VietQRService.QRPaymentInfo qrInfo = vietQRService.generateQRPaymentInfo(
                    amount.longValue(),
                    orderNumber
            );
            return new PaymentResult(true, "QR Code generated", null, qrInfo);
        }


        return new PaymentResult(false, "Invalid payment method", null, null);
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void publishOrderEvents(User user, Order order) {
        List<OrderCreatedEvent.OrderItemInfo> items = order.getOrderItems().stream()
                .map(orderItem -> new OrderCreatedEvent.OrderItemInfo(
                        orderItem.getProduct().getId(),
                        orderItem.getProduct().getName(),
                        orderItem.getQuantity(),
                        orderItem.getPrice()
                ))
                .collect(Collectors.toList());

        OrderCreatedEvent event = new OrderCreatedEvent(
                order.getId(),
                user.getId(),
                user.getEmail(),
                user.getName(),
                order.getTotal(),
                order.getShippingAddress(),
                items
        );

        // Publish to multiple queues
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.EMAIL_ROUTING_KEY,
                event
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ANALYTICS_ROUTING_KEY,
                event
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.INVENTORY_ROUTING_KEY,
                event
        );

        log.info("📨 Order events published to RabbitMQ for order: {}", order.getOrderNumber());
    }

    // ========== QUERY METHODS ==========

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
    }

    // ========== PAYMENT CONFIRMATION ==========

    /**
     * Xác nhận thanh toán QR đã hoàn tất
     * Cập nhật status: AWAITING_PAYMENT -> PENDING (chờ inventory xác nhận)
     */
    @Transactional
    public Order confirmPayment(Long orderId,Long userId){
        Order order = orderRepository.findById(orderId).orElseThrow(()->new RuntimeException("Order not found"));

        // Kiểm tra order có thuộc về user này không
        if(!order.getUser().getId().equals(userId)){
            throw new RuntimeException("Unauthorized access to order");
        }

        // Chỉ cho phép confirm nếu đang ở trạng thái AWAITING_PAYMENT
        if(order.getStatus() != Order.OrderStatus.AWAITING_PAYMENT){
            throw new RuntimeException("Order is not awaiting payment");
        }
        // Cập nhật status thành PENDING (chờ inventory service xác nhận)
        order.setStatus(Order.OrderStatus.PENDING);
        Order savedOrder = orderRepository.save(order);

        log.info("💳 Payment confirmed for order: {} - Status updated to PENDING",
                order.getOrderNumber());
        // Publish events để inventory service xử lý

        publishOrderEvents(order.getUser(), savedOrder);

        return savedOrder;
    }

    // ========== INNER CLASS ==========

    private static class PaymentResult {
        private final boolean success;
        private final String message;
        private final String redirectUrl;
        private final VietQRService.QRPaymentInfo qrPaymentInfo;

        public PaymentResult(boolean success, String message, String redirectUrl,
                             VietQRService.QRPaymentInfo qrPaymentInfo) {
            this.success = success;
            this.message = message;
            this.redirectUrl = redirectUrl;
            this.qrPaymentInfo = qrPaymentInfo;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getRedirectUrl() {
            return redirectUrl;
        }

        public VietQRService.QRPaymentInfo getQrPaymentInfo() {
            return qrPaymentInfo;
        }
    }
}