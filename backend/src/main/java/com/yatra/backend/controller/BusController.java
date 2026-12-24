package com.yatra.backend.controller;

import com.yatra.backend.dto.response.BusResponse;
import com.yatra.backend.service.BusService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/buses")
public class BusController {

    private final BusService busService;

    public BusController(BusService busService) {
        this.busService = busService;
    }

    @GetMapping
    public List<BusResponse> getAllBuses() {
        return busService.getAllBuses();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BusResponse> getBusById(
            @PathVariable("id") Long id) {

        return ResponseEntity.of(busService.getBusById(id));
    }

    @GetMapping("/filter")
    public List<BusResponse> filterBusesByType(
            @RequestParam("busType") String busType) {

        return busService.filterBusesByType(busType);
    }

    @GetMapping("/capacity")
    public List<BusResponse> filterBusesByCapacity(
            @RequestParam("minSeats") int minSeats) {

        return busService.filterBusesByCapacity(minSeats);
    }
}