package com.ecom.dto;

import com.ecom.service.VietQRService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long orderId;
    private String orderNumber;
    private BigDecimal totalAmount;
    private String status;
    private String message;
    private String redirectUrl; // For online payment (VNPAY, MOMO, etc.)
    private VietQRService.QRPaymentInfo qrPaymentInfo; // For QR payment

    // Constructor without payment info (for COD)
    public OrderResponse(Long orderId, String orderNumber, BigDecimal totalAmount,
                         String status, String message) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.totalAmount = totalAmount;
        this.status = status;
        this.message = message;
        this.redirectUrl = null;
        this.qrPaymentInfo = null;
    }
}