package com.ecom.repository;

import com.ecom.dto.CategoryRevenue;
import com.ecom.dto.MonthlyOrders;
import com.ecom.dto.QuaterlyRevenue;
import com.ecom.dto.TopProduct;
import com.ecom.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import java.util.List;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Order> findByOrderNumber(String orderNumber);
    List<Order> findAllByOrderByCreatedAtDesc();
    List<Order> findTop10ByOrderByCreatedAtDesc();

    @Query("""
            SELECT FUNCTION('MONTH',o.createdAt),SUM(o.total)
            FROM Order o
            WHERE FUNCTION('YEAR',o.createdAt) =:year
            GROUP BY FUNCTION('MONTH',o.createdAt)
            """)
    List<Object[]> findMonthlyRevenueByYear(Integer year);

    @Query("""
            SELECT new com.ecom.dto.TopProduct(oi.product.id,oi.product.name,SUM(oi.price*oi.quantity),SUM(oi.quantity))
            FROM OrderItem oi
            GROUP BY oi.product.id,oi.product.name
            ORDER BY SUM(oi.quantity) DESC
            """)
    List<TopProduct> findTopSellingProducts(Pageable pageable);

    @Query("""
           SELECT new com.ecom.dto.QuaterlyRevenue(((FUNCTION('MONTH', o.createdAt) - 1) / 3) + 1, SUM(o.total))
           FROM Order o
           WHERE FUNCTION('YEAR', o.createdAt) = :year
           GROUP BY ((FUNCTION('MONTH', o.createdAt) - 1) / 3) + 1
           ORDER BY ((FUNCTION('MONTH', o.createdAt) - 1) / 3) + 1
           """)
    List<QuaterlyRevenue> findQuarterlyRevenueByYear( int year);

    @Query("""
            SELECT new com.ecom.dto.MonthlyOrders(FUNCTION('MONTH',o.createdAt),COUNT(o.id))
            FROM Order o
            WHERE FUNCTION('YEAR',o.createdAt) = :year
            GROUP BY FUNCTION('MONTH',o.createdAt)
            """)
    List<MonthlyOrders> findMonthlyOrdersByYear(int year);

    @Query("""
            SELECT new com.ecom.dto.CategoryRevenue(oi.product.category.name,SUM(oi.price*oi.quantity))
            FROM OrderItem oi
            GROUP BY oi.product.category.name
            ORDER BY SUM(oi.price*oi.quantity) DESC
            """)
    List<CategoryRevenue> findRevenueByCategory();
}
