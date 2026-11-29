package com.coffeefinder.backend;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "reviews",
       uniqueConstraints = @UniqueConstraint(columnNames = {"cafe_id", "user_email"}))
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "cafe_id", nullable = false)
    public Long cafeId;

    @Column(name = "user_email", nullable = false)
    public String userEmail;

    @Column(name = "user_name")
    public String userName;

    @Column(nullable = false)
    public int rating;

    @Column(name = "comment_text", length = 1000)
    public String comment;

    @Column(name = "created_at", nullable = false)
    public Instant createdAt;

    public Review() {}
}