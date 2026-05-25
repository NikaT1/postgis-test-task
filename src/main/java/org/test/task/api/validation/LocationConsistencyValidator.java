package org.test.task.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.api.validation.annotation.LocationConsistency;

public class LocationConsistencyValidator implements ConstraintValidator<LocationConsistency, PlaceUpdateDto> {
    @Override
    public boolean isValid(PlaceUpdateDto dto, ConstraintValidatorContext context) {
        return (dto.getLat() == null && dto.getLon() == null) ||
               (dto.getLat() != null && dto.getLon() != null);
    }
}