package com.ecom.service;

import com.ecom.dto.CommentRequest;
import com.ecom.dto.CommentResponse;
import com.ecom.model.Comment;
import com.ecom.model.Product;
import com.ecom.model.User;
import com.ecom.repository.CommentRepository;
import com.ecom.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    private CommentResponse convertToResponse(Comment comment){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return new CommentResponse(
                comment.getId(),
                comment.getUser().getName(),
                comment.getContent(),
                comment.getRating(),
                comment.getCreatedAt().format(formatter)
        );
    }

    @Transactional
    public CommentResponse addComment(Long userId, CommentRequest commentRequest){
        User user = userService.getUserById(userId);
        Product product = productRepository.findById(commentRequest.getProductId())
                .orElseThrow(()->new RuntimeException("Product not found"));

        Comment comment = new Comment();
        comment.setProduct(product);
        comment.setUser(user);
        comment.setContent(commentRequest.getContent());
        comment.setRating(commentRequest.getRating());
        comment.setCreatedAt(LocalDateTime.now());
        Comment savedComment = commentRepository.save(comment);
        return convertToResponse(savedComment);
    }
    @Transactional
    public void deleteComment(Long userId,Long commentId){
        User user = userService.getUserById(userId);
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(()->new RuntimeException("Comment not found"));
        if(!comment.getUser().getId().equals(user.getId())){
            throw new RuntimeException("Unauthorized to delete this comment");
        }
        commentRepository.deleteById(commentId);
    }
    public List<CommentResponse> getProductComments(Long productId){
        return commentRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
}
