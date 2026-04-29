package com.winandronux.printmonitor.domain.model;

public enum PrinterAlert {
    PAPER_JAM("Paper Jam"),
    LOW_INK("Low Ink"),
    LOW_TONER("Low Toner"),
    LOW_PAPER("Low Paper"),
    NO_PAPER("No Paper"),
    DOOR_OPEN("Door Open"),
    COVER_OPEN("Cover Open"),
    OUTPUT_TRAY_FULL("Output Tray Full"),
    SERVICE_REQUIRED("Service Required"),
    OFFLINE("Offline"),
    OTHER("Other");

    private final String value;

    PrinterAlert(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
