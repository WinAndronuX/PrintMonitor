package com.winandronux.printmonitor.infrastructure.adapters.persistence.repositories;

import com.winandronux.printmonitor.infrastructure.adapters.persistence.entities.PrinterMetricsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaPrinterMetricsRepository
    extends JpaRepository<PrinterMetricsEntity, Long> {}
