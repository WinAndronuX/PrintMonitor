package com.winandronux.printmonitor.infrastructure.adapters.snmp.exceptions;

public abstract class SnmpException extends RuntimeException {
    public SnmpException(String message) {
        super(message);
    }

    public SnmpException(String message, Throwable cause) {
        super(message, cause);
    }
}
