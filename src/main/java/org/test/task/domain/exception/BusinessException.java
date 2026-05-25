package org.test.task.domain.exception;

public class BusinessException extends RuntimeException {

    public BusinessException(String message, Object... args) {
        super(message.formatted(args));
    }

}
