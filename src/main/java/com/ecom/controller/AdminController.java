package com.ecom.controller;

import com.ecom.dto.*;
import com.ecom.model.Category;
import com.ecom.model.Order;
import com.ecom.model.Product;
import com.ecom.model.User;
import com.ecom.repository.CategoryRepository;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;

    // ==================== DASHBOARD STATISTICS ====================

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> getDashboard(){
        DashboardStats dashboardStats = new DashboardStats();
        dashboardStats.setTotalOrders(orderRepository.count());
        dashboardStats.setTotalProducts(productRepository.count());
        dashboardStats.setTotalUsers(userRepository.count());

        BigDecimal totalRevenue = orderRepository.findAll().stream()
                                .map(Order::getTotal)
                                .reduce(BigDecimal.ZERO,BigDecimal::add);

        dashboardStats.setTotalRevenue(totalRevenue.doubleValue());

        List<Order> recentOrders = orderRepository.findTop10ByOrderByCreatedAtDesc();
        List<RecentOrdersDTO> recentOrdersDTO = recentOrders.stream()
                .map(order ->{
                    RecentOrdersDTO obj = new RecentOrdersDTO();
                    obj.setUsername(order.getUser().getName());
                    obj.setId(order.getId());
                    obj.setTotalAmount((order.getTotal()));
                    return obj;
                }).collect(Collectors.toList());
        dashboardStats.setRecentOrdersDTO(recentOrdersDTO);

        List<Product> lowStockProducts = productRepository.findByStockLessThan(10);
        dashboardStats.setLowStockProducts(lowStockProducts);

        return ResponseEntity.ok(dashboardStats);
    }

    // ==================== Product Management ====================
    @GetMapping("/products")
    public ResponseEntity<List<ProductDTO>> getAllProducts(){
        List<Product> products = productRepository.findAll();
        List<ProductDTO> allProducts = products.stream()
                .map(product -> {
                    ProductDTO productDTO = new ProductDTO();
                    productDTO.setId(product.getId());
                    productDTO.setName(product.getName());
                    productDTO.setPrice(product.getPrice());
                    productDTO.setStockQuantity(product.getStock());
                    productDTO.setCategoryName(product.getCategory().getName());
                    productDTO.setDescription(product.getDescription());
                    productDTO.setImageUrl(product.getImageURL());
                    return productDTO;
                }).collect(Collectors.toList());

        return ResponseEntity.ok(allProducts);
    }
    @GetMapping("products/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id){
        Product product = productRepository.findById(id).orElseThrow(()-> new RuntimeException("Product not found"));
        return ResponseEntity.ok(product);
    }
    @PostMapping("products")
    public ResponseEntity<Product> createProduct(@RequestBody ProductRequest productRequest){
        Product product = new Product();
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStock(productRequest.getStockQuantity());
        product.setImageURL(productRequest.getImageUrl());

        if(productRequest.getCategoryId() != null){
            Category category = categoryRepository.findById(productRequest.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        Product savedProduct = productRepository.save(product);
        return  ResponseEntity.ok(savedProduct);
    }

    @PutMapping("products/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest productRequest
    ){
        Product product = productRepository.findById(id).orElseThrow(()->new RuntimeException("Product not found"));

        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setStock(productRequest.getStockQuantity());
        product.setImageURL(productRequest.getImageUrl());

        if(productRequest.getCategoryId() != null){
            Category category = categoryRepository.findById(productRequest.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        Product updatedProduct = productRepository.save(product);

        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
    }

    // ==================== ORDER MANAGEMENT ====================
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponseAdmin>> getAllOrder(){
        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();
        List<OrderResponseAdmin> orderResponseAdmins = orders.stream()
                .map(order -> {
                    OrderResponseAdmin orderResponseAdmin = new OrderResponseAdmin();
                    orderResponseAdmin.setOrderId(order.getId());
                    orderResponseAdmin.setUserName(order.getUser().getName());
                    orderResponseAdmin.setTotalAmount(order.getTotal());
                    orderResponseAdmin.setStatus(order.getStatus().toString());
                    orderResponseAdmin.setOrderDate(order.getCreatedAt());
                    return orderResponseAdmin;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(orderResponseAdmins);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id){
        Order order = orderRepository.findById(id).orElseThrow(()->new RuntimeException("Order not found"));
        return ResponseEntity.ok(order);
    }

    @PutMapping("/orders/{id}")
    public ResponseEntity<Order> updateOrder(
            @PathVariable Long id,
            @RequestBody Map<String,String> body
    ){
        Order order = orderRepository.findById(id).orElseThrow(()->new RuntimeException("Order not found"));
        String status = body.get("status");
        order.setStatus(Order.OrderStatus.valueOf(status.toUpperCase()));
        Order updateOrder = orderRepository.save(order);
        return ResponseEntity.ok(updateOrder);
    }

    // ==================== USER MANAGEMENT ====================

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUser(){
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id){
        return ResponseEntity.ok(userRepository.findById(id).orElseThrow(()->new RuntimeException("User not found")));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String,String>> deleteUser(@PathVariable Long id){
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryRepository.findAll());
    }

}
