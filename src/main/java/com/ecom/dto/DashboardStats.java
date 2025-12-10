package com.ecom.dto;

import com.ecom.model.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStats {
    private Long totalOrders;
    private Double totalRevenue;
    private Long totalUsers;
    private Long totalProducts;
    private List<RecentOrdersDTO> recentOrdersDTO;
    private List<Product> lowStockProducts;

}
