package com.ecom.helper;

import com.ecom.model.Product;

import java.math.BigDecimal;

public class ProductSalesData {
    private Product product;
    private Integer totalQuantity = 0;
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    public ProductSalesData (Product product){
        this.product = product;
    }
    public void addQuantity(Integer quantity){
        this.totalQuantity+=quantity;
    }
    public void addTotalRevenue(BigDecimal revenue){
        this.totalRevenue.add(revenue);
    }

    public Product getProduct() { return product; }
    public Integer getTotalQuantity() { return totalQuantity; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
}
