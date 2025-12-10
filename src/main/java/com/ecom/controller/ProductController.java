package com.ecom.controller;

import com.ecom.dto.CommentResponse;
import com.ecom.dto.ProductDTO;
import com.ecom.service.CommentService;
import com.ecom.service.ProductService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final CommentService commentService;

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts(){
        return  ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id){
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable Long categoryId){
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId));
}

    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam String keyword){
        return ResponseEntity.ok(productService.searchProduct(keyword));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentResponse>> getProductComments(@PathVariable Long id){
        return ResponseEntity.ok(commentService.getProductComments(id));
    }
}
