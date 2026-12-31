package com.yatra.backend.controller;


import com.yatra.backend.dto.request.CreateCityRequest;
import com.yatra.backend.dto.request.UpdateCityRequest;
import com.yatra.backend.dto.response.CityResponse;
import com.yatra.backend.service.CityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cities")
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @GetMapping
    public List<CityResponse> getAllCities(){
        return cityService.getAllCities();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CityResponse> getCityById(
            @PathVariable("id") Long id) {

        return ResponseEntity.of(cityService.getCityById(id));
    }

    @GetMapping("/filter")
    public List<CityResponse> filterCitiesByRegion(
            @RequestParam("region") String region) {

        return cityService.filterCitiesByRegion(region);
    }

    @GetMapping("/name")
    public List<CityResponse> filterCitiesByName(
            @RequestParam("name") String name) {

        return cityService.filterCitiesByName(name);
    }


    @GetMapping("/search")
    public List<CityResponse> filterCitiesByKeyword(
            @RequestParam("keyword") String keyword) {

        return cityService.filterCitiesByKeyword(keyword);
    }

    @GetMapping("/count")
    public long countCitiesByRegion(
            @RequestParam("region") String region) {

        return cityService.countCitiesByRegion(region);
    }

    @PostMapping
    public ResponseEntity<CityResponse> createCity(
           @Valid @RequestBody CreateCityRequest request) {
        CityResponse response = cityService.createCity(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CityResponse> updateCity(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateCityRequest request) {

        CityResponse response = cityService.updateCity(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCity(
            @PathVariable("id") Long id) {

        cityService.deleteCity(id);

        return ResponseEntity.noContent().build();
    }

}
