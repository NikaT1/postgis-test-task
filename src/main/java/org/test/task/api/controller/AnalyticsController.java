package org.test.task.api.controller;

import jakarta.validation.Valid;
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
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam double radius,
            @RequestParam(required = false) PlaceType type,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "20") int limit) {

        if (lat < -90 || lat > 90) throw new IllegalArgumentException("lat must be between -90 and 90");
        if (lon < -180 || lon > 180) throw new IllegalArgumentException("lon must be between -180 and 180");
        if (radius <= 0) throw new IllegalArgumentException("radius must be positive");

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