package com.winandronux.printmonitor.infrastructure.adapters.snmp.exceptions;

public class SnmpProtocolException extends SnmpException {
    public SnmpProtocolException(String message) {
        super(message);
    }

    public SnmpProtocolException(String message, Throwable cause) {
        super(message, cause);
    }
}
