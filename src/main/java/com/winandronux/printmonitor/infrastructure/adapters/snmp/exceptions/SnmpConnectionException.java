package com.winandronux.printmonitor.infrastructure.adapters.snmp.exceptions;

public class SnmpConnectionException extends SnmpException {
    public SnmpConnectionException(String address, Throwable cause) {
        super("Failed to connect to SNMP device at " + address, cause);
    }

    public SnmpConnectionException(String message) {
        super(message);
    }
}
