package com.ecom.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String orderNumber;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @EqualsAndHashCode.Exclude // <-- THÊM DÒNG NÀY
    @ToString.Exclude         // <-- THÊM DÒNG NÀY
    @com.fasterxml.jackson.annotation.JsonIgnore // <-- THÊM DÒNG NÀY
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @EqualsAndHashCode.Exclude // <-- THÊM DÒNG NÀY
    @ToString.Exclude         // <-- THÊM DÒNG NÀY
    @com.fasterxml.jackson.annotation.JsonIgnore // <-- THÊM DÒNG NÀY
    private List<OrderItem> orderItems = new java.util.ArrayList<>();;

    @Column(nullable = false)
    private BigDecimal subtotal;

    @Column(nullable = false)
    private BigDecimal shippingFee;

    @Column(nullable = false)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    private String shippingAddress;
    private String paymentMethod;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (orderNumber == null) {
            orderNumber = "ORD" + System.currentTimeMillis();
        }
    }

    public enum OrderStatus {
        PENDING,
        AWAITING_PAYMENT,
        CONFIRMED,
        PROCESSING,
        SHIPPING,
        COMPLETED,
        CANCELLED
    }
}