package com.winandronux.printmonitor.domain.port.out;

import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.model.PrinterMetrics;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PrinterRepository {
    Optional<Printer> findById(UUID id);
    Optional<Printer> findBySerialNumber(String serial);

    List<Printer> findAll();

    Printer save(Printer device);

    PrinterMetrics updateMetrics(UUID id, PrinterMetrics metrics);

    void deleteById(UUID id);
}
