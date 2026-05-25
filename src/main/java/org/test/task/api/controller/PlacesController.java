package org.test.task.api.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.test.task.api.dto.PlaceCreateDto;
import org.test.task.api.dto.PlaceResponseDto;
import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.api.mapper.PlaceMapper;
import org.test.task.db.model.Place;
import org.test.task.domain.service.PlaceService;

import static org.test.task.api.mapper.PlaceMapper.toPlaceResponseDto;

@RestController
@RequestMapping("/api/v1/places")
@RequiredArgsConstructor
public class PlacesController {
    private final PlaceService placeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlaceResponseDto create(@Valid @RequestBody PlaceCreateDto dto) {
        Place place = placeService.create(dto);
        return toPlaceResponseDto(place);
    }

    @GetMapping
    public Page<PlaceResponseDto> list(
            @RequestParam(defaultValue = "0") @Min(0) int offset,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {

        Pageable pageable = PageRequest.of(offset / limit, limit);
        return placeService.getAll(pageable).map(PlaceMapper::toPlaceResponseDto);
    }

    @GetMapping("/{id}")
    public PlaceResponseDto get(@PathVariable Long id) {
        return toPlaceResponseDto(placeService.getById(id));
    }

    @PatchMapping("/{id}")
    public PlaceResponseDto update(@PathVariable Long id, @Valid @RequestBody PlaceUpdateDto dto) {
        return toPlaceResponseDto(placeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        placeService.delete(id);
    }

}