package org.test.task.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import org.test.task.api.validation.annotation.LocationConsistency;
import org.test.task.constants.enums.PlaceType;

@Data
@LocationConsistency
public class PlaceUpdateDto {
    private String name;
    private PlaceType type;
    private String description;

    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    private Double lat;

    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    private Double lon;
}