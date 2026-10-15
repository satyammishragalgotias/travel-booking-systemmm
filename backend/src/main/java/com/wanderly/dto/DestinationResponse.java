package com.wanderly.dto;

import com.wanderly.model.Destination;
import java.math.BigDecimal;

public class DestinationResponse {
    private Long id;
    private String name;
    private String country;
    private BigDecimal price;
    private String image;
    private String description;

    public DestinationResponse() {
    }

    public DestinationResponse(Long id, String name, String country, BigDecimal price, String image, String description) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.price = price;
        this.image = image;
        this.description = description;
    }

    public static DestinationResponse fromEntity(Destination d) {
        return new DestinationResponse(
                d.getId(),
                d.getName(),
                d.getCountry(),
                d.getStartingPrice(),
                d.getImageUrl(),
                d.getDescription()
        );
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
