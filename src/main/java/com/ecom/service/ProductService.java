package com.ecom.service;

import com.ecom.dto.ProductDTO;
import com.ecom.model.Product;
import com.ecom.repository.CommentRepository;
import com.ecom.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CommentRepository commentRepository;
    private ProductDTO convertToDTO(Product product){
        Double avgRating = commentRepository.findAverageRatingByProductId(product.getId());
        Integer commentCount = commentRepository.countByProductId(product.getId());

        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getImageURL(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                avgRating != null ? avgRating : 0.0,
                commentCount
        );
    }

    public List<ProductDTO> getAllProducts(){
        return productRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> getProductsByCategory(Long categoryId){
        return productRepository.findByCategoryId(categoryId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> searchProduct(String keyword){
        return productRepository.findByName(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ProductDTO getProductById(Long productId){
        Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        return convertToDTO(product);
    }

    @Transactional
    public void decreaseStock(Long productId, Integer quantity){
        Product product = productRepository.findById(productId).orElseThrow(()-> new RuntimeException("Product not found"));
        if (product.getStock() < quantity){
            throw new RuntimeException("Insufficient stock for product: "+ product.getName());
        }
        product.setStock(product.getStock()-quantity);
        productRepository.save(product);
    }

    @Transactional
    public void increaseStock(Long productId, Integer quantity){
        Product product = productRepository.findById(productId).orElseThrow(()-> new RuntimeException("Product not found"));
        product.setStock(product.getStock()+quantity);
        productRepository.save(product);
    }
}
