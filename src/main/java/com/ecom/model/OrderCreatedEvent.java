package com.ecom.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCreatedEvent implements Serializable {
    private Long orderId;
    private Long userId;
    private String userEmail;
    private String userName;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private List<OrderItemInfo> items;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderItemInfo implements Serializable{
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal price;
    }

}
