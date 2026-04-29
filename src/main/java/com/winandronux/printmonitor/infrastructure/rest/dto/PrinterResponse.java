package com.winandronux.printmonitor.infrastructure.rest.dto;

import com.winandronux.printmonitor.domain.model.PrinterBrand;
import com.winandronux.printmonitor.domain.model.Printer;
import java.util.UUID;

public record PrinterResponse(
    UUID id,
    String name,
    String ipAddress,
    PrinterBrand brand,
    String model,
    String serialNumber
) {
    public PrinterResponse(Printer printer) {
        this(
            printer.id(),
            printer.name(),
            printer.ipAddress(),
            printer.brand(),
            printer.model(),
            printer.serialNumber()
        );
    }
}
