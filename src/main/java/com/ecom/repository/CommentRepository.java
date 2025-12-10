package com.ecom.repository;

import com.ecom.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByProductIdOrderByCreatedAtDesc(Long productId);
    List<Comment> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT AVG(c.rating) FROM Comment c WHERE c.product.id= :productId")
    Double findAverageRatingByProductId(Long productId);
    Integer countByProductId(Long id);


}