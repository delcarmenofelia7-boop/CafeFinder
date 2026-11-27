package com.coffeefinder.backend;

import jakarta.persistence.*;

@Entity
@Table(name = "favorites", uniqueConstraints = @UniqueConstraint(columnNames = {"user_email", "cafe_id"}))
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_email", nullable = false)
    public String userEmail;

    @Column(name = "cafe_id", nullable = false)
    public Long cafeId;

    public Favorite() {}

    public Favorite(String userEmail, Long cafeId) {
        this.userEmail = userEmail;
        this.cafeId = cafeId;
    }
}