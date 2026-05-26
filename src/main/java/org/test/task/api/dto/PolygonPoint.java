package org.test.task.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PolygonPoint {
    @DecimalMin("-180")
    @DecimalMax("180")
    private double lon;
    @DecimalMin("-90")
    @DecimalMax("90")
    private double lat;
}