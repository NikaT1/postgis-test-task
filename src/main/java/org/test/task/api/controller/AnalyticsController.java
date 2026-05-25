package org.test.task.api.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.test.task.api.dto.NearbyPlaceDto;
import org.test.task.api.dto.PlaceResponseDto;
import org.test.task.api.dto.PolygonCheckRequest;
import org.test.task.api.mapper.PlaceMapper;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;
import org.test.task.domain.service.GeoAnalyticsService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final GeoAnalyticsService analyticsService;

    @GetMapping("/search-nearby")
    public Page<NearbyPlaceDto> searchNearby(
            @RequestParam @Min(-90) @Max(90) double lat,
            @RequestParam @Min(-180) @Max(180) double lon,
            @RequestParam @Positive double radius,
            @RequestParam(required = false) PlaceType type,
            @RequestParam(defaultValue = "0") @Min(0) int offset,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        Pageable pageable = PageRequest.of(offset / limit, limit);
        return analyticsService.searchNearby(lat, lon, radius, type, pageable);
    }

    @PostMapping("/polygon-check")
    public List<PlaceResponseDto> polygonCheck(@Valid @RequestBody PolygonCheckRequest request) {
        List<Place> places = analyticsService.findInsidePolygon(request.getPolygon());
        return places.stream()
                .map(PlaceMapper::toPlaceResponseDto)
                .toList();
    }
}