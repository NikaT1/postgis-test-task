package org.test.task.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.test.task.constants.enums.PlaceType;

@Data
@AllArgsConstructor
public class NearbyPlaceDto {
    private Long id;
    private String name;
    private PlaceType type;
    private String description;
    private Double lat;
    private Double lon;
    private Double distanceMeters;
}