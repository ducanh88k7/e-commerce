package com.ecom.dto;

import lombok.Data;

@Data
public class MonthlyOrders {
    private String month;
    private Integer orders;

    public MonthlyOrders(Integer month,Long orders){
        this.orders = orders!=null ? orders.intValue() : 0;
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        this.month = monthNames[month-1];
    }
    public MonthlyOrders() {
    }
}
