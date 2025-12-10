package com.ecom.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String name;

    private String phone;
    private String address;

    @Enumerated(EnumType.STRING)
    private Role role = Role.CUSTOMER;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @EqualsAndHashCode.Exclude // <-- THÊM DÒNG NÀY
    @ToString.Exclude         // <-- THÊM DÒNG NÀY
    @com.fasterxml.jackson.annotation.JsonIgnore // <-- THÊM DÒNG NÀY
    private List<Order> orders;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @EqualsAndHashCode.Exclude // <-- THÊM DÒNG NÀY
    @ToString.Exclude         // <-- THÊM DÒNG NÀY
    @com.fasterxml.jackson.annotation.JsonIgnore // <-- THÊM DÒNG NÀY
    private List<Comment> comments;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @EqualsAndHashCode.Exclude // <-- THÊM DÒNG NÀY
    @ToString.Exclude
    private Cart cart;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    public enum Role {
        CUSTOMER, ADMIN
    }
}