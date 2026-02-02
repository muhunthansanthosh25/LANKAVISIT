package com.tourguidesystem.LANKA.VISIT.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "places")
public class Place {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 150)
    @Column(nullable = false)
    private String name;

    @Size(max = 2000)
    private String description;

    private Double latitude;
    private Double longitude;

    @Size(max = 255)
    private String location; // e.g., Dambulla Road, Sigiriya

    @Size(max = 100)
    private String district; // e.g., Matale

    @Size(max = 100)
    private String type; // e.g., Heritage, Beach, Park

    @Min(1)
    @Max(5)
    private Integer rating; // 1-5

    @Size(max = 255)
    private String timings; // e.g., 7:00 AM - 5:30 PM

    private Double price; // Entry price if any

    @Size(max = 2000)
    private String highlights; // bullet-like text

    @Size(max = 1000)
    private String imageUrl; // URL to display on user page

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getTimings() { return timings; }
    public void setTimings(String timings) { this.timings = timings; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getHighlights() { return highlights; }
    public void setHighlights(String highlights) { this.highlights = highlights; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}


