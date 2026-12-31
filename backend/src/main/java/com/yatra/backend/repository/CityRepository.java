package com.yatra.backend.repository;

import com.yatra.backend.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CityRepository extends JpaRepository<City, Long> {

    List<City> findByRegionIgnoreCase(String region);

    // Task 1
    List<City> findByNameIgnoreCase(String name);

    // Task 2
    List<City> findByNameContainingIgnoreCase(String keyword);

    // Task 3
    long countByRegionIgnoreCase(String region);

    boolean existsByNameIgnoreCaseAndRegionIgnoreCase(
            String name, String region);

    boolean existsByNameIgnoreCaseAndRegionIgnoreCaseAndIdNot(
            String name,
            String region,
            Long id
    );
}
