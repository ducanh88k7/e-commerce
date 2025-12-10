package com.ecom.service;

import com.ecom.dto.CartItemDTO;
import com.ecom.dto.CartItemResponse;
import com.ecom.dto.CartResponse;
import com.ecom.model.Cart;
import com.ecom.model.CartItem;
import com.ecom.model.Product;
import com.ecom.model.User;
import com.ecom.repository.CartRepository;
import com.ecom.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    private CartResponse convertToResponse(Cart cart){
        List<CartItemResponse> items = cart.getItems().stream()
                .map(item ->{
                    BigDecimal subtotal = item.getProduct().getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new CartItemResponse(
                            item.getId(),
                            item.getProduct().getId(),
                            item.getProduct().getName(),
                            item.getProduct().getPrice(),
                            item.getQuantity(),
                            item.getProduct().getImageURL(),
                            subtotal
                    );
                })
                .collect(Collectors.toList());
        BigDecimal totalAmount = items.stream().map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO,BigDecimal::add);
        return  new CartResponse(
                cart.getId(),
                items,
                totalAmount
        );
    }

    @Transactional
    public CartResponse addToCart(Long userId, CartItemDTO cartItemDTO){
        User user = userService.getUserById(userId);

        Cart cart = cartRepository.findByUserId(userId).orElseGet(()->{
            Cart newCart = new Cart();
            newCart.setUser(user);
            return cartRepository.save(newCart);
        });

        Product product = productRepository.findById(cartItemDTO.getProductId()).orElseThrow(()->new RuntimeException("Product not found"));

        if(cartItemDTO.getQuantity() > product.getStock()){
            throw new RuntimeException("Insufficient stock");
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(cartItemDTO.getProductId()))
                .findFirst()
                .orElse(null);
        if(existingItem != null){
            existingItem.setQuantity(existingItem.getQuantity()+ cartItemDTO.getQuantity());
        }
        else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(cartItemDTO.getQuantity());
            cart.getItems().add(newItem);
        }
        Cart savedCart = cartRepository.save(cart);
        return convertToResponse(cart);
    }
    @Transactional
    public CartResponse updateCartItem(Long userId, Long itemId, Integer quantity){
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(()->new RuntimeException("Cart not found"));

        CartItem item = cart.getItems().stream().filter(i -> i.getId().equals(itemId)).findFirst().orElseThrow(()->new RuntimeException("Item not found"));


        if(quantity < 0){
            cart.getItems().remove(item);
        }
        else{
            if (item.getProduct().getStock()<quantity){
                throw new RuntimeException("Insufficient stock");
            }
            item.setQuantity(quantity);
        }
        Cart savedCart = cartRepository.save(cart);
        return convertToResponse(savedCart);
    }
    @Transactional
    public void removeFromCart(Long userId, Long itemId){
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(()->new RuntimeException("Cart not found"));
        cart.getItems().removeIf(item -> item.getId().equals(itemId));
        cartRepository.save(cart);
    }
    @Transactional
    public void clearCart(Long userId){
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(()->new RuntimeException("Cart not found"));
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public CartResponse getCart(Long userId){
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(()-> new RuntimeException("Cart not found"));
        return convertToResponse(cart);
    }
}
