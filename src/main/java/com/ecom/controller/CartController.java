package com.ecom.controller;


import com.ecom.config.CustomUserDetails;
import com.ecom.dto.CartItemDTO;
import com.ecom.dto.CartResponse;
import com.ecom.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponse> getCart(Authentication auth){
        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId = customUserDetails.getUserId();
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @PostMapping("/add")
    public ResponseEntity<CartResponse> addToCart(
            Authentication auth,
            @RequestBody CartItemDTO cartItemDTO){

        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId = customUserDetails.getUserId();
        return ResponseEntity.ok(cartService.addToCart(userId,cartItemDTO));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateCartItem(
            Authentication auth,
            @PathVariable Long itemId,
            @RequestParam Integer quantity
    ){
        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId =  customUserDetails.getUserId();
        return ResponseEntity.ok(cartService.updateCartItem(userId,itemId,quantity));
    }

    @DeleteMapping("items/{itemId}")
    public ResponseEntity<Void> deleteFromCart(
            Authentication auth,
            @PathVariable Long itemId
    ){
        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        Long userId =  customUserDetails.getUserId();
        cartService.removeFromCart(userId, itemId);
        return ResponseEntity.ok().build();
    }
}
