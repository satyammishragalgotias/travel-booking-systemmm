package com.wanderly.dto;

import com.wanderly.model.TourPackage;
import java.math.BigDecimal;

public class PackageResponse {
    private Long id;
    private Long destinationId;
    private String title;
    private String location;
    private String days;
    private BigDecimal price;
    private String image;
    private String tag;
    private String description;
    private Integer availableSlots;

    public PackageResponse() {
    }

    public PackageResponse(Long id, Long destinationId, String title, String location, String days,
                           BigDecimal price, String image, String tag, String description, Integer availableSlots) {
        this.id = id;
        this.destinationId = destinationId;
        this.title = title;
        this.location = location;
        this.days = days;
        this.price = price;
        this.image = image;
        this.tag = tag;
        this.description = description;
        this.availableSlots = availableSlots;
    }

    public static PackageResponse fromEntity(TourPackage p) {
        return new PackageResponse(
                p.getId(),
                p.getDestinationId(),
                p.getTitle(),
                p.getLocation(),
                p.getDays(),
                p.getPrice(),
                p.getImageUrl(),
                p.getTag(),
                p.getDescription(),
                p.getAvailableSlots()
        );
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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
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
}
