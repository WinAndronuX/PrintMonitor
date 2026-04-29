package com.winandronux.printmonitor.domain.exception;

import java.util.UUID;

public class PrinterNotFoundException extends RuntimeException {

    public PrinterNotFoundException(UUID id) {
        super("Printer with id: " + id + " not found");
    }

    public PrinterNotFoundException(String serialNumber) {
        super("Printer with serial number: " + serialNumber + " not found");
    }
}
