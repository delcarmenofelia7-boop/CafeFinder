package com.coffeefinder.backend;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * One customer review. A user can review a cafe once (they can edit or delete it).
 * Stored in the new table "reviews"; no existing table is touched.
 */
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
    public String userEmail;   // never sent to the browser

    @Column(name = "user_name")
    public String userName;

    @Column(nullable = false)
    public int rating;         // 1 to 5

    @Column(name = "comment_text", length = 1000)
    public String comment;     // optional

    @Column(name = "created_at", nullable = false)
    public Instant createdAt;

    public Review() {}
}