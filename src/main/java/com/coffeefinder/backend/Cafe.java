package com.coffeefinder.backend;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "cafe_places")
public class Cafe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String name;

    public double lat;
    public double lon;

    @Transient
    public double distance; // Haversine distance, never saved

    public boolean hasWifi;
    public boolean hasOutlet;
    public boolean hasAC;
    public boolean isStudyFriendly;

    public String imageUrl;
    public double rating;
    public boolean isOpen;
    public int reviewCount;

    @Column(length = 1000)
    public String about;

    public String address;
    public String phone;
    public String category = "Coffee Shop";
    public String openingHours;

    // Admin-managed owner details (there is no owner login anymore)
    public String ownerName;
    public String ownerEmail;
    public boolean isVerified = false;

    public Cafe() {}

    public Cafe(String name, double lat, double lon, boolean hasWifi, boolean hasOutlet,
                String imageUrl, double rating, boolean isOpen, int reviewCount, String about) {
        this.name = name;
        this.lat = lat;
        this.lon = lon;
        this.hasWifi = hasWifi;
        this.hasOutlet = hasOutlet;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.isOpen = isOpen;
        this.reviewCount = reviewCount;
        this.about = about;
    }
}