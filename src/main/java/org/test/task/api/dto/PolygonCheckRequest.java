package org.test.task.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PolygonCheckRequest {
    @NotNull
    @Size(min = 3)
    private List<@Valid PolygonPoint> polygon;
}