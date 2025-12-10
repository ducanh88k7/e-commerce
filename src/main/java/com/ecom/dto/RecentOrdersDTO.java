package com.ecom.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RecentOrdersDTO {
    private Long id;
    private String username;
    private BigDecimal totalAmount;
}
