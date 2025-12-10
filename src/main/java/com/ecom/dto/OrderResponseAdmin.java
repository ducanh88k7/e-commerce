package com.ecom.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderResponseAdmin {
    private Long orderId;
    private String userName;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime orderDate;
}
