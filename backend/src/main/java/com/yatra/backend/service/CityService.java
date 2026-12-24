package com.yatra.backend.service;

import com.yatra.backend.dto.response.CityResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CityService {
    public List<CityResponse> getAllCities() {
        return List.of(
                new CityResponse(1L, "Yangon", "Yangon Region"),
                new CityResponse(2L, "Mandalay", "Mandalay Region"),
                new CityResponse(3L, "Bagan", "Mandalay Region")
        );
    }

    public Optional<CityResponse> getCityById(Long id){
        List<CityResponse> cities = getAllCities();

        for (CityResponse city : cities){
            if (city.getId().equals(id)){
                return Optional.of(city);
            }
        }
        return Optional.empty();
    }

    public List<CityResponse> filterCitiesByRegion(String region) {

        List<CityResponse> cities = getAllCities();

        List<CityResponse> filteredCities = new ArrayList<>();

        for (CityResponse city : cities) {

            if (city.getRegion().equalsIgnoreCase(region)) {
                filteredCities.add(city);
            }
        }
        return filteredCities;
    }

}
