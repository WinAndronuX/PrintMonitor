package com.winandronux.printmonitor.domain.model;

public enum PrinterBrand {
    HP("HP"),
    EPSON("Epson"),
    BROTHER("Brother"),
    GENERIC("Generic");

    private final String value;

    PrinterBrand(String value) {
        this.value = value;
    }

    public String toString() {
        return value;
    }
}
