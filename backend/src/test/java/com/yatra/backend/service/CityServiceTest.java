package com.yatra.backend.service;

import com.yatra.backend.dto.request.CreateCityRequest;
import com.yatra.backend.dto.request.UpdateCityRequest;
import com.yatra.backend.dto.response.CityResponse;
import com.yatra.backend.entity.City;
import com.yatra.backend.exception.CityNotFoundException;
import com.yatra.backend.exception.DuplicateCityException;
import com.yatra.backend.repository.CityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CityServiceTest {

    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private CityService cityService;

    @Test
    void getAllCities_shouldReturnAllCities() {

        // Arrange
        City city1 = new City("Yangon", "Yangon Region");
        City city2 = new City("Mandalay", "Mandalay Region");

        when(cityRepository.findAll())
                .thenReturn(List.of(city1, city2));

        // Act
        List<CityResponse> result = cityService.getAllCities();

        // Assert
        assertEquals(2, result.size());

        assertEquals("Yangon", result.get(0).getName());
        assertEquals("Yangon Region", result.get(0).getRegion());

        assertEquals("Mandalay", result.get(1).getName());
        assertEquals("Mandalay Region", result.get(1).getRegion());

        verify(cityRepository).findAll();
    }

    @Test
    void getAllCities_shouldReturnEmptyList_whenNoCitiesExist() {

        // Arrange
        when(cityRepository.findAll()).thenReturn(List.of());

        // Act
        List<CityResponse> result = cityService.getAllCities();

        // Assert
        assertTrue(result.isEmpty());
        verify(cityRepository).findAll();
    }

    @Test
    void getCityById_shouldReturnCity_whenCityExists() {

        // Arrange
        City city = new City("Yangon", "Yangon Region");

        when(cityRepository.findById(1L))
                .thenReturn(Optional.of(city));

        // Act
        Optional<CityResponse> result =
                cityService.getCityById(1L);

        // Assert
        assertTrue(result.isPresent());

        CityResponse response = result.orElseThrow();

        assertEquals("Yangon", response.getName());
        assertEquals("Yangon Region", response.getRegion());

        verify(cityRepository).findById(1L);
    }

    @Test
    void getCityById_shouldReturnEmpty_whenCityDoesNotExist() {

        // Arrange
        when(cityRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act
        Optional<CityResponse> result = cityService.getCityById(999L);

        // Assert
        assertTrue(result.isEmpty());
        verify(cityRepository).findById(999L);
    }

    @Test
    void createCity_shouldReturnCity_whenCityDoesNotExist() {

        // Arrange
        CreateCityRequest request = new CreateCityRequest("Kalaw", "Shan State");

        when(cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCase(
                "Kalaw", "Shan State"))
                .thenReturn(false);

        when(cityRepository.save(any(City.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CityResponse result = cityService.createCity(request);

        // Assert
        assertEquals("Kalaw", result.getName());
        assertEquals("Shan State", result.getRegion());

        verify(cityRepository).existsByNameIgnoreCaseAndRegionIgnoreCase(
                "Kalaw", "Shan State");
        verify(cityRepository).save(any(City.class));
    }

    @Test
    void createCity_shouldThrowException_whenCityAlreadyExists() {

        // Arrange
        CreateCityRequest request =
                new CreateCityRequest("Yangon", "Yangon Region");

        when(cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCase(
                "Yangon", "Yangon Region"))
                .thenReturn(true);

        // Act & Assert
        DuplicateCityException exception = assertThrows(
                DuplicateCityException.class,
                () -> cityService.createCity(request)
        );

        assertEquals("City already exists in this region",
                exception.getMessage());

        verify(cityRepository, never()).save(any(City.class));
    }

    @Test
    void updateCity_shouldReturnUpdatedCity_whenCityExists() {

        // Arrange
        City city = new City("Kalaw", "Shan State");
        UpdateCityRequest request =
                new UpdateCityRequest("Kalaw", "Southern Shan State");

        when(cityRepository.findById(11L)).thenReturn(Optional.of(city));
        when(cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCaseAndIdNot(
                "Kalaw", "Southern Shan State", 11L))
                .thenReturn(false);

        // Act
        CityResponse result = cityService.updateCity(11L, request);

        // Assert
        assertEquals("Kalaw", result.getName());
        assertEquals("Southern Shan State", result.getRegion());
        assertEquals("Southern Shan State", city.getRegion());

        verify(cityRepository).findById(11L);
        verify(cityRepository).existsByNameIgnoreCaseAndRegionIgnoreCaseAndIdNot(
                "Kalaw", "Southern Shan State", 11L);
    }

    @Test
    void updateCity_shouldThrowException_whenCityDoesNotExist() {

        // Arrange
        UpdateCityRequest request = new UpdateCityRequest("Kalaw", "Shan State");
        when(cityRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        CityNotFoundException exception = assertThrows(
                CityNotFoundException.class,
                () -> cityService.updateCity(999L, request)
        );

        assertEquals("City not found with id: 999", exception.getMessage());
        verify(cityRepository).findById(999L);
    }

    @Test
    void updateCity_shouldThrowException_whenCityAlreadyExists() {

        // Arrange
        City city = new City("Kalaw", "Shan State");
        UpdateCityRequest request =
                new UpdateCityRequest("Yangon", "Yangon Region");

        when(cityRepository.findById(11L)).thenReturn(Optional.of(city));
        when(cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCaseAndIdNot(
                "Yangon", "Yangon Region", 11L))
                .thenReturn(true);

        // Act & Assert
        DuplicateCityException exception = assertThrows(
                DuplicateCityException.class,
                () -> cityService.updateCity(11L, request)
        );

        assertEquals("City already exists in this region", exception.getMessage());
        assertEquals("Kalaw", city.getName());
        assertEquals("Shan State", city.getRegion());

        verify(cityRepository).findById(11L);
        verify(cityRepository).existsByNameIgnoreCaseAndRegionIgnoreCaseAndIdNot(
                "Yangon", "Yangon Region", 11L);
    }

    @Test
    void deleteCity_shouldDeleteCity_whenCityExists() {

        // Arrange
        City city = new City("Kalaw", "Shan State");
        when(cityRepository.findById(11L)).thenReturn(Optional.of(city));

        // Act
        cityService.deleteCity(11L);

        // Assert
        verify(cityRepository).findById(11L);
        verify(cityRepository).delete(city);
    }

    @Test
    void deleteCity_shouldThrowException_whenCityDoesNotExist() {

        // Arrange
        when(cityRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        CityNotFoundException exception = assertThrows(
                CityNotFoundException.class,
                () -> cityService.deleteCity(999L)
        );

        assertEquals("City not found with id: 999", exception.getMessage());
        verify(cityRepository).findById(999L);
        verify(cityRepository, never()).delete(any(City.class));
    }

}
