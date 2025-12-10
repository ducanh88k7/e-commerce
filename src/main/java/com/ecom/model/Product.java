package com.ecom.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.AbstractList;
import java.util.List;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock;

    private String imageURL;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    @EqualsAndHashCode.Exclude // <-- THÊM DÒNG NÀY
    @ToString.Exclude         // <-- THÊM DÒNG NÀY
    @com.fasterxml.jackson.annotation.JsonIgnore // <-- THÊM DÒNG NÀY
    private Category category;

    @OneToMany(mappedBy = "product",cascade = CascadeType.ALL)
    @EqualsAndHashCode.Exclude // <-- THÊM DÒNG NÀY
    @ToString.Exclude         // <-- THÊM DÒNG NÀY
    @com.fasterxml.jackson.annotation.JsonIgnore // <-- THÊM DÒNG NÀY
    private List<Comment> comments;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreated(){
        createdAt = LocalDateTime.now();
    }

}
