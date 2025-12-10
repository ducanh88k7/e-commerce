package com.ecom.controller;


import com.ecom.dto.*;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    // ==================== DOANH THU THEO THÁNG ====================
    @GetMapping("/revenue/monthly")
    public ResponseEntity<List<MonthlyRevenue>> getMonthlyRevenue(
            @RequestParam(required = false) Integer year
    ){
        int targetYear = year!=null ? year : LocalDateTime.now().getYear();
        List<Object[]> rawRevenues = orderRepository.findMonthlyRevenueByYear(targetYear);

        Map<Integer,BigDecimal> revenueMap = rawRevenues.stream()
                .collect(Collectors.toMap(
                   arr->(Integer) arr[0],
                   arr->(BigDecimal) arr[1]
                ));

        List<MonthlyRevenue> finalMonthlyRevenue = new ArrayList<>();
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        for(int month=1;month<=12;month++){
            MonthlyRevenue monthlyRevenue = new MonthlyRevenue();
            monthlyRevenue.setMonth(monthNames[month-1]);
            monthlyRevenue.setMonthNumber(month);
            if(revenueMap.containsKey(month)){
                monthlyRevenue.setRevenue(revenueMap.get(month).doubleValue());
            }
            else {
                monthlyRevenue.setRevenue(0.0);
            }
            finalMonthlyRevenue.add(monthlyRevenue);
        }
        return ResponseEntity.ok(finalMonthlyRevenue);
    }

    // ==================== DOANH THU THEO QUÝ ====================
    @GetMapping("/revenue/quaterly")
    public ResponseEntity<List<QuaterlyRevenue>> getQuaterlyRevenue(
            @RequestParam(required = false) Integer year
    ){
        int targetYear = year!=null ? year : LocalDateTime.now().getYear();
        List<QuaterlyRevenue> actualRevenues = orderRepository.findQuarterlyRevenueByYear(targetYear);

        // Chuyển đổi List thành Map<Tên Quý, Đối tượng QuaterlyRevenue>
        Map<String,QuaterlyRevenue> revenueMap = actualRevenues.stream()
                .collect(Collectors.toMap(
                   QuaterlyRevenue::getQuarter,
                   qr->qr,
                        (qr1, qr2) -> {   // merge function
                            qr1.setRevenue(qr1.getRevenue() + qr2.getRevenue());
                            return qr1;
                        }
                ));
        List<QuaterlyRevenue> finalQuarterlyRevenues = new ArrayList<>();
        String[] allQuarters = {"Quý 1", "Quý 2", "Quý 3", "Quý 4"};

        for(String quaterName:allQuarters){
            if(revenueMap.containsKey(quaterName)){
                finalQuarterlyRevenues.add(revenueMap.get(quaterName));
            }
            else{
                QuaterlyRevenue missingRevenue = new QuaterlyRevenue();
                missingRevenue.setQuarter(quaterName);
                missingRevenue.setRevenue(0.0);
                finalQuarterlyRevenues.add(missingRevenue);
            }
        }
        return  ResponseEntity.ok(finalQuarterlyRevenues);
    }

    // ==================== SỐ ĐƠN HÀNG THEO THÁNG ====================
    @GetMapping("/orders/monthly")
    public ResponseEntity<List<MonthlyOrders>> getMonthlyOrders(
        @RequestParam(required = false) Integer year
    ){
        int targetYear = year!=null ? year : LocalDateTime.now().getYear();

        List<MonthlyOrders> rawOrders = orderRepository.findMonthlyOrdersByYear(targetYear);
        Map<String,Integer> ordersMap = rawOrders.stream().
                collect(Collectors.toMap(
                   arr->arr.getMonth(),
                   arr->arr.getOrders()
                ));

        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        List<MonthlyOrders> finalMonthlyOrders = new ArrayList<>();
        for(int month =1;month<=12;month++){
            MonthlyOrders monthlyOrders = new MonthlyOrders();
            monthlyOrders.setMonth(monthNames[month-1]);
            if(ordersMap.containsKey(monthNames[month-1])){
                monthlyOrders.setOrders(ordersMap.get(monthNames[month-1]));
            }
            else{
                monthlyOrders.setOrders(0);
            }
            finalMonthlyOrders.add(monthlyOrders);
        }
        return ResponseEntity.ok(finalMonthlyOrders);
    }

    // ==================== TOP SẢN PHẨM BÁN CHẠY ====================
    @GetMapping("/products/top-selling")
    public ResponseEntity<List<TopProduct>> getTopSellingProducts(
            @RequestParam(defaultValue = "10") Integer limit
    ){
        Pageable pageable = PageRequest.ofSize(limit);

        List<TopProduct> topProducts = orderRepository.findTopSellingProducts(pageable);

        return ResponseEntity.ok(topProducts);
    }

    // ==================== THỐNG KÊ THEO CATEGORY ====================
    @GetMapping("/revenue/by-category")
    public ResponseEntity<List<CategoryRevenue>> getRevenueByCategory(){
        return ResponseEntity.ok(orderRepository.findRevenueByCategory());
    }
}
