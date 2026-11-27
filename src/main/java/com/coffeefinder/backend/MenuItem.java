package com.coffeefinder.backend;

import jakarta.persistence.*;

@Entity
@Table(name = "menu_items")
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long cafeId;

    @Column(nullable = false)
    public String name;

    public String description;
    public double price;
    public String category; 
    public String imageUrl;

    public MenuItem() {}
}