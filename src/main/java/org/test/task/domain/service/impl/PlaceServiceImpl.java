package org.test.task.domain.service.impl;

import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.test.task.api.dto.PlaceCreateDto;
import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.db.model.Place;
import org.test.task.db.repository.PlaceRepository;
import org.test.task.domain.service.PlaceService;

@Service
@RequiredArgsConstructor
public class PlaceServiceImpl implements PlaceService {
    private final PlaceRepository placeRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    @Override
    public Place create(PlaceCreateDto dto) {
        Point point = geometryFactory.createPoint(new Coordinate(dto.getLon(), dto.getLat()));
        Place place = new Place();
        place.setName(dto.getName());
        place.setType(dto.getType());
        place.setDescription(dto.getDescription());
        place.setLocation(point);
        return placeRepository.save(place);
    }

    @Override
    public Page<Place> getAll(Pageable pageable) {
        return placeRepository.findAll(pageable);
    }

    @Override
    public Place getById(Long id) {
        return placeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Place not found"));
    }

    @Override
    public Place update(Long id, PlaceUpdateDto dto) {
        Place place = getById(id);
        if (dto.getName() != null) place.setName(dto.getName());
        if (dto.getType() != null) place.setType(dto.getType());
        if (dto.getDescription() != null) place.setDescription(dto.getDescription());
        if (dto.getLat() != null && dto.getLon() != null) {
            Point point = geometryFactory.createPoint(new Coordinate(dto.getLon(), dto.getLat()));
            place.setLocation(point);
        } else if (dto.getLat() != null || dto.getLon() != null) {
            throw new IllegalArgumentException("Both lat and lon must be provided for location update");
        }
        return placeRepository.save(place);
    }

    @Override
    public void delete(Long id) {
        placeRepository.deleteById(id);
    }
}