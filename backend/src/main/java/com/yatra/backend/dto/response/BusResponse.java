package com.yatra.backend.dto.response;

public class BusResponse {
    private Long id;
    private String busNumber;
    private String busType;
    private int totalSeats;
    private boolean airConditioned;

    public BusResponse(Long id, String busNumber, String busType, int totalSeats, boolean airConditioned) {
        this.id = id;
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
