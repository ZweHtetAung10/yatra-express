package com.yatra.backend.controller;

import com.yatra.backend.dto.response.CityResponse;
import com.yatra.backend.service.CityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.yatra.backend.dto.request.CreateCityRequest;
import com.yatra.backend.exception.DuplicateCityException;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.yatra.backend.dto.request.UpdateCityRequest;
import com.yatra.backend.exception.CityNotFoundException;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@WebMvcTest(CityController.class)
class CityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CityService cityService;

    @Test
    void getCityById_shouldReturn200_whenCityExists() throws Exception {

        // Arrange
        CityResponse city = new CityResponse(
                1L,
                "Yangon",
                "Yangon Region"
        );

        when(cityService.getCityById(1L))
                .thenReturn(Optional.of(city));

        // Act & Assert
        mockMvc.perform(get("/api/cities/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Yangon"))
                .andExpect(jsonPath("$.region").value("Yangon Region"));

        verify(cityService).getCityById(1L);
    }

    @Test
    void getCityById_shouldReturn404_whenCityDoesNotExist() throws Exception {

        // Arrange
        when(cityService.getCityById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/cities/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));

        verify(cityService).getCityById(999L);
    }

    @Test
    void createCity_shouldReturn201_whenRequestIsValid() throws Exception {

        // Arrange
        CityResponse response =
                new CityResponse(11L, "Kalaw", "Shan State");

        when(cityService.createCity(any(CreateCityRequest.class)))
                .thenReturn(response);

        String requestBody = """
            {
                "name": "Kalaw",
                "region": "Shan State"
            }
            """;

        // Act & Assert
        mockMvc.perform(post("/api/cities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.name").value("Kalaw"))
                .andExpect(jsonPath("$.region").value("Shan State"));

        verify(cityService).createCity(any(CreateCityRequest.class));
    }

    @Test
    void createCity_shouldReturn400_whenRequestIsInvalid() throws Exception {

        // Arrange
        String requestBody = """
            {
                "name": "   ",
                "region": ""
            }
            """;

        // Act & Assert
        mockMvc.perform(post("/api/cities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name")
                        .value("City name is required"))
                .andExpect(jsonPath("$.errors.region")
                        .value("Region is required"));

        verifyNoInteractions(cityService);
    }

    @Test
    void createCity_shouldReturn409_whenCityAlreadyExists()
            throws Exception {

        // Arrange
        when(cityService.createCity(any(CreateCityRequest.class)))
                .thenThrow(new DuplicateCityException(
                        "City already exists in this region"
                ));

        String requestBody = """
            {
                "name": "Yangon",
                "region": "Yangon Region"
            }
            """;

        // Act & Assert
        mockMvc.perform(post("/api/cities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("City already exists in this region"));

        verify(cityService).createCity(any(CreateCityRequest.class));
    }

    @Test
    void updateCity_shouldReturn200_whenRequestIsValid()
            throws Exception {

        // Arrange
        CityResponse response =
                new CityResponse(11L, "Kalaw", "Southern Shan State");

        when(cityService.updateCity(
                eq(11L), any(UpdateCityRequest.class)))
                .thenReturn(response);

        String requestBody = """
            {
                "name": "Kalaw",
                "region": "Southern Shan State"
            }
            """;

        // Act & Assert
        mockMvc.perform(put("/api/cities/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.name").value("Kalaw"))
                .andExpect(jsonPath("$.region")
                        .value("Southern Shan State"));

        verify(cityService).updateCity(
                eq(11L), any(UpdateCityRequest.class));
    }

    @Test
    void updateCity_shouldReturn404_whenCityDoesNotExist()
            throws Exception {

        // Arrange
        when(cityService.updateCity(
                eq(999L), any(UpdateCityRequest.class)))
                .thenThrow(new CityNotFoundException(999L));

        String requestBody = """
            {
                "name": "Kalaw",
                "region": "Shan State"
            }
            """;

        // Act & Assert
        mockMvc.perform(put("/api/cities/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("City not found with id: 999"));

        verify(cityService).updateCity(
                eq(999L), any(UpdateCityRequest.class));
    }

    @Test
    void updateCity_shouldReturn400_whenRequestIsInvalid()
            throws Exception {

        // Arrange
        String requestBody = """
            {
                "name": "   ",
                "region": ""
            }
            """;

        // Act & Assert
        mockMvc.perform(put("/api/cities/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name")
                        .value("City name is required"))
                .andExpect(jsonPath("$.errors.region")
                        .value("Region is required"));

        verifyNoInteractions(cityService);
    }

    @Test
    void updateCity_shouldReturn409_whenCityAlreadyExists()
            throws Exception {

        // Arrange
        when(cityService.updateCity(eq(11L), any(UpdateCityRequest.class)))
                .thenThrow(new DuplicateCityException(
                        "City already exists in this region"
                ));

        String requestBody = """
            {
                "name": "Yangon",
                "region": "Yangon Region"
            }
            """;

        // Act & Assert
        mockMvc.perform(put("/api/cities/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("City already exists in this region"));

        verify(cityService).updateCity(eq(11L), any(UpdateCityRequest.class));
    }

    @Test
    void deleteCity_shouldReturn204_whenCityExists()
            throws Exception {

        // Act & Assert
        mockMvc.perform(delete("/api/cities/11"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(cityService).deleteCity(11L);
    }

    @Test
    void deleteCity_shouldReturn404_whenCityDoesNotExist()
            throws Exception {

        // Arrange
        doThrow(new CityNotFoundException(999L))
                .when(cityService)
                .deleteCity(999L);

        // Act & Assert
        mockMvc.perform(delete("/api/cities/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("City not found with id: 999"));

        verify(cityService).deleteCity(999L);
    }
}
