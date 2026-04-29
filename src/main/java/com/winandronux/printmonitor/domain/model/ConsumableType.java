package com.winandronux.printmonitor.domain.model;

public enum ConsumableType {
    PAPER("Paper"),
    INK("Ink"),
    TONER("Toner"),
    WASTE_TONER("Waste Toner"),
    PRINT_HEAD("Print head"),
    FUSER("Fuser"),
    MAINTENANCE_KIT("Maintenance Kit"),
    STAPLES("Staples"),
    DEVELOPER("Developer"),
    OTHER("Other");

    private final String value;

    ConsumableType(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
