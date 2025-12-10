package com.ecom.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopProduct {
    private Long productId;
    private String productName;
    private Integer quantitySold;
    private Double revenue; // Doanh thu

    public TopProduct(Long productId, String productName, BigDecimal totalRevenue,Long totalQuantity){

        this.productId = productId;
        this.productName = productName;
        this.revenue = totalRevenue!=null ? totalRevenue.doubleValue() : 0.0;
        this.quantitySold = totalQuantity!=null ? totalQuantity.intValue() : 0;
    }
}
