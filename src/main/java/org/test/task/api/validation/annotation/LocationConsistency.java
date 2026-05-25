package org.test.task.api.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import org.test.task.api.validation.LocationConsistencyValidator;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LocationConsistencyValidator.class)
public @interface LocationConsistency {
    String message() default "Both lat and lon must be provided together or both absent";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}