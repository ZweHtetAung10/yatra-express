package com.yatra.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "buses")
public class Bus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String busNumber;

    @Column(nullable = false, length = 100)
    private String busType;

    @Column(nullable = false)
    private int totalSeats;

    @Column(nullable = false)
    private boolean airConditioned;

    protected Bus() {
    }

    public Bus(String busNumber, String busType, int totalSeats, boolean airConditioned) {
        this.busNumber = busNumber;
        this.busType = busType;
        this.totalSeats = totalSeats;
        this.airConditioned = airConditioned;
    }

    public Long getId() {
        return id;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public String getBusType() {
        return busType;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public boolean isAirConditioned() {
        return airConditioned;
    }
}
