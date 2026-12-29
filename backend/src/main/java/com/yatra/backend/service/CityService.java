package com.yatra.backend.service;

import com.yatra.backend.dto.request.CreateCityRequest;
import com.yatra.backend.dto.request.UpdateCityRequest;
import com.yatra.backend.dto.response.CityResponse;
import com.yatra.backend.entity.City;
import com.yatra.backend.exception.CityNotFoundException;
import com.yatra.backend.exception.DuplicateCityException;
import com.yatra.backend.repository.CityRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CityService {

    private final CityRepository cityRepository;

    /**Constructor**/
    public CityService(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    /**Get All Cities**/
    public List<CityResponse> getAllCities() {
        return cityRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**Find City By ID**/
    public Optional<CityResponse> getCityById(Long id) {
        return cityRepository.findById(id)
                .map(this::toResponse);
    }

    /**Find City By Region**/
    public List<CityResponse> filterCitiesByRegion(String region) {
        return cityRepository.findByRegionIgnoreCase(region)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**Find City By Name**/
    public List<CityResponse> filterCitiesByName(String name) {
        return cityRepository.findByNameIgnoreCase(name)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**Find City By Keyword**/
    public List<CityResponse> filterCitiesByKeyword(String keyword) {
        return cityRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Count City By Region
     **/
    public long countCitiesByRegion(String region) {
        return cityRepository.countByRegionIgnoreCase(region);
    }


    /**Mapping From City Entity to City ResponseDTO**/
    private CityResponse toResponse(City city) {
        return new CityResponse(
                city.getId(),
                city.getName(),
                city.getRegion()
        );
    }

    /**Create City**/
    public CityResponse createCity(CreateCityRequest request) {

        String name = request.getName().strip();
        String region = request.getRegion().strip();

        if (cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCase(
                name, region)) {

            throw new DuplicateCityException(
                    "City already exists in this region"
            );
        }

        City city = new City(name, region);

        City savedCity = cityRepository.save(city);

        return toResponse(savedCity);
    }

    /**Update City**/
    @Transactional
    public CityResponse updateCity(Long id, UpdateCityRequest request){
        City city = cityRepository.findById(id)
                .orElseThrow(() -> new CityNotFoundException(id));

        String name =request.getName().strip();
        String region = request.getRegion().strip();

        if (cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCaseAndIdNot(
                name,region,id)) {

            throw new DuplicateCityException(
                    "City already exists in this region"
            );
        }

        city.updateDetails(name, region);

        return toResponse(city);
    }

    /**Delete City**/
    @Transactional
    public void deleteCity(Long id) {

        City city = cityRepository.findById(id)
                .orElseThrow(() -> new CityNotFoundException(id));

        cityRepository.delete(city);
    }
}