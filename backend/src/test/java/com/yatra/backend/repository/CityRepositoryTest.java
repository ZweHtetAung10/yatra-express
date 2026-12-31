package com.yatra.backend.repository;

import com.yatra.backend.entity.City;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class CityRepositoryTest {

    @Autowired
    private CityRepository cityRepository;

    @Test
    void findByRegionIgnoreCase_shouldReturnMatchingCities() {

        // Arrange
        cityRepository.save(new City("Yangon", "Yangon Region"));
        cityRepository.save(new City("Mandalay", "Mandalay Region"));
        cityRepository.save(new City("Bagan", "Mandalay Region"));

        // Act
        List<City> result =
                cityRepository.findByRegionIgnoreCase("mandalay region");

        // Assert
        assertEquals(2, result.size());

        assertTrue(result.stream()
                .anyMatch(city -> city.getName().equals("Mandalay")));

        assertTrue(result.stream()
                .anyMatch(city -> city.getName().equals("Bagan")));
    }

    @Test
    void findByNameIgnoreCase_shouldReturnMatchingCity() {

        // Arrange
        cityRepository.save(new City("Yangon", "Yangon Region"));
        cityRepository.save(new City("Mandalay", "Mandalay Region"));

        // Act
        List<City> result = cityRepository.findByNameIgnoreCase("yangon");

        // Assert
        assertEquals(1, result.size());
        City city = result.get(0);
        assertEquals("Yangon", city.getName());
        assertEquals("Yangon Region", city.getRegion());
    }

    @Test
    void findByNameContainingIgnoreCase_shouldReturnMatchingCities() {

        // Arrange
        cityRepository.save(new City("Yangon", "Yangon Region"));
        cityRepository.save(new City("Mandalay", "Mandalay Region"));
        cityRepository.save(new City("Bagan", "Mandalay Region"));

        // Act
        List<City> result =
                cityRepository.findByNameContainingIgnoreCase("AN");

        // Assert
        assertEquals(3, result.size());
    }

    @Test
    void countByRegionIgnoreCase_shouldReturnCorrectCount() {

        // Arrange
        cityRepository.save(new City("Yangon", "Yangon Region"));
        cityRepository.save(new City("Mandalay", "Mandalay Region"));
        cityRepository.save(new City("Bagan", "Mandalay Region"));

        // Act
        long count = cityRepository.countByRegionIgnoreCase("mandalay region");

        // Assert
        assertEquals(2L, count);
    }

    @Test
    void existsByNameIgnoreCaseAndRegionIgnoreCase_shouldReturnTrue() {

        // Arrange
        cityRepository.save(new City("Kalaw", "Shan State"));

        // Act
        boolean exists =
                cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCase(
                        "kalaw", "shan state");

        // Assert
        assertTrue(exists);
    }

    @Test
    void existsByNameAndRegionAndIdNot_shouldExcludeCurrentCity() {

        // Arrange
        City city = cityRepository.save(new City("Kalaw", "Shan State"));

        // Act
        boolean exists =
                cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCaseAndIdNot(
                        "Kalaw", "Shan State", city.getId());

        // Assert
        assertFalse(exists);
    }

    @Test
    void existsByNameAndRegionAndIdNot_shouldDetectAnotherCity() {

        // Arrange
        City kalaw = cityRepository.save(new City("Kalaw", "Shan State"));
        cityRepository.save(new City("Yangon", "Yangon Region"));

        // Act
        boolean exists =
                cityRepository.existsByNameIgnoreCaseAndRegionIgnoreCaseAndIdNot(
                        "Yangon", "Yangon Region", kalaw.getId());

        // Assert
        assertTrue(exists);
    }
}
