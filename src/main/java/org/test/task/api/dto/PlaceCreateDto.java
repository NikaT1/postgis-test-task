package org.test.task.api.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.test.task.constants.enums.PlaceType;

@Data
public class PlaceCreateDto {
    @NotBlank
    private String name;

    @NotNull
    private PlaceType type;

    private String description;

    @NotNull
    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    private Double lat;

    @NotNull
    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    private Double lon;
}