package com.yatra.backend.service;

import com.yatra.backend.dto.response.BusResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BusService {

    public List<BusResponse> getAllBuses() {
        return List.of(
                new BusResponse(1L, "YGN-1234", "VIP", 30, true),
                new BusResponse(2L, "MDY-5678", "Normal", 45, true),
                new BusResponse(3L, "NPT-9012", "VIP", 30, true),
                new BusResponse(4L, "YGN-4567", "Normal", 40, false)
        );
    }

    public Optional<BusResponse> getBusById(Long id) {

        List<BusResponse> buses = getAllBuses();

        for (BusResponse bus : buses) {
            if (bus.getId().equals(id)) {
                return Optional.of(bus);
            }
        }

        return Optional.empty();
    }

    public List<BusResponse> filterBusesByType(String busType) {

        List<BusResponse> filteredBuses = new ArrayList<>();

        for (BusResponse bus : getAllBuses()) {
            if (bus.getBusType().equalsIgnoreCase(busType)) {
                filteredBuses.add(bus);
            }
        }

        return filteredBuses;
    }

    public List<BusResponse> filterBusesByCapacity(int minSeats) {

        List<BusResponse> filteredBuses = new ArrayList<>();

        for (BusResponse bus : getAllBuses()) {
            if (bus.getTotalSeats() >= minSeats) {
                filteredBuses.add(bus);
            }
        }

        return filteredBuses;
    }
}