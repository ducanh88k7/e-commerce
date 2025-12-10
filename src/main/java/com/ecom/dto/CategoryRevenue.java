package com.ecom.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CategoryRevenue {
    private String category;
    private Double revenue;

    public CategoryRevenue(String category, BigDecimal revenue){
        this.category = category;
        this.revenue = revenue!=null ? revenue.doubleValue() : 0;
    }
}
