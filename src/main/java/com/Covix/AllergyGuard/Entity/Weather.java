package com.Covix.AllergyGuard.Entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "weather")
@Data
public class Weather {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int weather_id;

    private Double temperature;
    private Double humidity;

    @Column(name = "pollen_level")
    private String pollen_level;


    @Column(name = "air_quality")
    private String airQuality;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;


    @Column(name = "record_date")
    private LocalDateTime recordDate;

    @Column(name = "person_id")
    private Integer personId;

    @PrePersist
    protected void onCreate() {
        recordDate = LocalDateTime.now();
    }
}