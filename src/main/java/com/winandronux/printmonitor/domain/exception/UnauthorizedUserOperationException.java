package com.winandronux.printmonitor.domain.exception;

public class UnauthorizedUserOperationException extends RuntimeException {
    public UnauthorizedUserOperationException(String message) {
        super(message);
    }
}
