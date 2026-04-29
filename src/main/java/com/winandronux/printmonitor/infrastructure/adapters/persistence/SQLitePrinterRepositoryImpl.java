package com.winandronux.printmonitor.infrastructure.adapters.persistence;

import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.model.PrinterMetrics;
import com.winandronux.printmonitor.domain.port.out.PrinterRepository;
import com.winandronux.printmonitor.infrastructure.adapters.persistence.entities.PrinterEntity;
import com.winandronux.printmonitor.infrastructure.adapters.persistence.entities.PrinterMetricsEntity;
import com.winandronux.printmonitor.infrastructure.adapters.persistence.repositories.JpaPrinterMetricsRepository;
import com.winandronux.printmonitor.infrastructure.adapters.persistence.repositories.JpaPrinterRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SQLitePrinterRepositoryImpl implements PrinterRepository {

    private final JpaPrinterRepository jpaPrinterRepository;
    private final JpaPrinterMetricsRepository jpaPrinterMetricsRepository;

    @Override
    public Optional<Printer> findById(UUID id) {
        return jpaPrinterRepository.findById(id).map(PrinterEntity::toDomain);
    }

    @Override
    public Optional<Printer> findBySerialNumber(String serial) {
        return jpaPrinterRepository
            .findBySerialNumber(serial)
            .map(PrinterEntity::toDomain);
    }

    @Override
    public List<Printer> findAll() {
        return jpaPrinterRepository
            .findAll()
            .stream()
            .map(PrinterEntity::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public Printer save(Printer device) {
        PrinterEntity entity = PrinterEntity.fromDomain(device);
        return jpaPrinterRepository.save(entity).toDomain();
    }

    @Override
    public PrinterMetrics updateMetrics(UUID id, PrinterMetrics metrics) {
        PrinterMetricsEntity entity = PrinterMetricsEntity.fromDomain(id, metrics);
        return jpaPrinterMetricsRepository.save(entity).toDomain();
    }

    @Override
    public void deleteById(UUID id) {
        jpaPrinterRepository.deleteById(id);
    }
}
