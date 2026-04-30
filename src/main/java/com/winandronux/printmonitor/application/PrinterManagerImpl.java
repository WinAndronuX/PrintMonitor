package com.winandronux.printmonitor.application;

import com.winandronux.printmonitor.domain.exception.PrinterNotFoundException;
import com.winandronux.printmonitor.domain.model.Consumable;
import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.model.PrinterAlert;
import com.winandronux.printmonitor.domain.model.PrinterMetrics;
import com.winandronux.printmonitor.domain.model.PrinterStatus;
import com.winandronux.printmonitor.domain.port.in.PrinterManager;
import com.winandronux.printmonitor.domain.port.out.DriverFactory;
import com.winandronux.printmonitor.domain.port.out.PrinterRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class PrinterManagerImpl implements PrinterManager {

    private final PrinterRepository repo;
    private final DriverFactory snmpDriverFactory;
    private final DriverFactory cupsDriverFactory;

    public PrinterManagerImpl(
        PrinterRepository repo,
        @Qualifier("snmpDriverFactory") DriverFactory snmp,
        @Qualifier("cupsDriverFactory") DriverFactory cups
    ) {
        this.repo = repo;
        this.snmpDriverFactory = snmp;
        this.cupsDriverFactory = cups;
    }

    @Override
    public Printer registerPrinter(Printer printer) {
        return repo.save(printer);
    }

    @Override
    public Printer getPrinterById(UUID id) {
        var result = repo.findById(id);
        if (result.isEmpty()) {
            throw new PrinterNotFoundException(id);
        }

        return result.get();
    }

    @Override
    public Printer getPrinterBySerialNumber(String serial) {
        var result = repo.findBySerialNumber(serial);
        if (result.isEmpty()) {
            throw new PrinterNotFoundException(serial);
        }

        return result.get();
    }

    @Override
    public List<Printer> getAllPrinters() {
        return repo.findAll();
    }

    @Override
    public PrinterMetrics refreshMetrics(UUID id) {
        var printerResult = repo.findById(id);
        if (printerResult.isEmpty()) throw new PrinterNotFoundException(id);

        var printer = printerResult.get();

        var driver = snmpDriverFactory.getDriver(printer);

        PrinterStatus status = PrinterStatus.OFFLINE;
        List<Consumable> consumables = List.of();
        List<PrinterAlert> alerts = List.of();

        try {
            status = driver.getStatus().orElse(PrinterStatus.OFFLINE);
            consumables = driver.getConsumables();
            alerts = driver.getAlerts();

            // Actualizar info básica si falta
            if (printer.model() == null || printer.serialNumber() == null) {
                String model = printer.model() != null ? printer.model() : driver.getModel().orElse("Unknown Model");
                String serial = printer.serialNumber() != null ? printer.serialNumber() : driver.getSerialNumber().orElse("Unknown Serial");
                
                printer = new Printer(
                    printer.id(),
                    printer.name(),
                    printer.ipAddress(),
                    printer.brand(),
                    model,
                    serial,
                    printer.snmp()
                );
                repo.save(printer);
            }
        } catch (Throwable e) {
            System.err.println("CRITICAL ERROR during refreshMetrics:");
            e.printStackTrace();
        }

        var now = LocalDateTime.now();

        return repo.updateMetrics(
            id,
            new PrinterMetrics(now, status, consumables, alerts)
        );
    }
}
