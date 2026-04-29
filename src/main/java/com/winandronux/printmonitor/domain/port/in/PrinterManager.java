package com.winandronux.printmonitor.domain.port.in;

import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.model.PrinterMetrics;
import java.util.List;
import java.util.UUID;

public interface PrinterManager {
    Printer registerPrinter(Printer printer);

    Printer getPrinterById(UUID id);
    Printer getPrinterBySerialNumber(String serial);

    List<Printer> getAllPrinters();

    PrinterMetrics refreshMetrics(UUID id);
}
