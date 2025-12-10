package com.ecom.controller;

import com.ecom.config.CustomUserDetails;
import com.ecom.dto.CartResponse;
import com.ecom.dto.OrderRequest;
import com.ecom.dto.OrderResponse;
import com.ecom.model.Order;
import com.ecom.service.OrderService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            Authentication auth,
            @RequestBody OrderRequest orderRequest){
        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId = customUserDetails.getUserId();
    return ResponseEntity.ok(orderService.createOrder(userId,orderRequest));
    }

    @GetMapping
    public ResponseEntity<List<Order>> getUserOrders(
            Authentication auth
    ){
        CustomUserDetails customUserDetails =(CustomUserDetails) auth.getPrincipal();
        Long userID = customUserDetails.getUserId();
        return ResponseEntity.ok(orderService.getUserOrders(userID));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id){
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    /**
     * User xác nhận đã thanh toán QR
     */
    @PostMapping("/{id}/confirm-payment")
    public ResponseEntity<Order> confirmPayment(
            @PathVariable Long id,
            Authentication auth){
        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId = customUserDetails.getUserId();
        return ResponseEntity.ok(orderService.confirmPayment(id, userId));
    }
}
