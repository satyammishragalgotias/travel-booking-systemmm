package com.wanderly.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Destination {
    private Long id;
    private String name;
    private String country;
    private BigDecimal startingPrice;
    private String imageUrl;
    private String description;
    private LocalDateTime createdAt;

    public Destination() {
    }

    public Destination(Long id, String name, String country, BigDecimal startingPrice, String imageUrl, String description, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.startingPrice = startingPrice;
        this.imageUrl = imageUrl;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public BigDecimal getStartingPrice() {
        return startingPrice;
    }

    public void setStartingPrice(BigDecimal startingPrice) {
        this.startingPrice = startingPrice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
