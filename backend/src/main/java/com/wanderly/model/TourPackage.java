package com.wanderly.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TourPackage {
    private Long id;
    private Long destinationId;
    private String title;
    private String location;
    private String days;
    private BigDecimal price;
    private String imageUrl;
    private String tag;
    private String description;
    private Integer availableSlots;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TourPackage() {
    }

    public TourPackage(Long id, Long destinationId, String title, String location, String days, BigDecimal price,
                       String imageUrl, String tag, String description, Integer availableSlots,
                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.destinationId = destinationId;
        this.title = title;
        this.location = location;
        this.days = days;
        this.price = price;
        this.imageUrl = imageUrl;
        this.tag = tag;
        this.description = description;
        this.availableSlots = availableSlots;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDestinationId() {
        return destinationId;
    }

    public void setDestinationId(Long destinationId) {
        this.destinationId = destinationId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDays() {
        return days;
    }

    public void setDays(String days) {
        this.days = days;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getAvailableSlots() {
        return availableSlots;
    }

    public void setAvailableSlots(Integer availableSlots) {
        this.availableSlots = availableSlots;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
