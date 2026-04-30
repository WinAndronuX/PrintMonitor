package com.winandronux.printmonitor.domain.model;

public enum PrinterStatus {
    ONLINE("Online"),
    OFFLINE("Offline"),
    WARNING("Warning"),
    ERROR("Error"),
    UNKNOWN("Unknown");

    private final String value;

    PrinterStatus(String value) {
        this.value = value;
    }

    public String toString() {
        return value;
    }
}
