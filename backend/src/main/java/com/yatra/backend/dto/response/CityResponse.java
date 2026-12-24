package com.yatra.backend.dto.response;

public class CityResponse {
    private Long id;
    private String name;
    private String region;

    public CityResponse(Long id, String name, String region) {
        this.id = id;
        this.name = name;
        this.region = region;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }
}
