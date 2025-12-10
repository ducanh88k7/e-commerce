package com.ecom.dto;

import lombok.Data;

@Data
public class MonthlyRevenue {
    private String month;
    private Integer monthNumber;
    private Double revenue;
}
