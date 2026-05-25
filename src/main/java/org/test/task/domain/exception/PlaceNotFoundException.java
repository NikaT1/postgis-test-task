package org.test.task.domain.exception;

public class PlaceNotFoundException extends BusinessException {

    private final static String MSG = "Place with id %s not found";

    public PlaceNotFoundException(Long id) {
        super(MSG, id);
    }

}
