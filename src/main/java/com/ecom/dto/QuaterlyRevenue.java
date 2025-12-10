package com.ecom.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class QuaterlyRevenue {
    private String quarter;
    private Double revenue;

    // Constructor cho JPQL Projection
    public QuaterlyRevenue(Integer quarterNumber, BigDecimal totalRevenue) {
        this.quarter = "Quý " + quarterNumber;
        this.revenue = totalRevenue != null ? totalRevenue.doubleValue() : 0.0;
    }
    public QuaterlyRevenue() {} // Constructor mặc định
}
