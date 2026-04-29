package com.winandronux.printmonitor.infrastructure.adapters.persistence.repositories;

import com.winandronux.printmonitor.infrastructure.adapters.persistence.entities.PrinterEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaPrinterRepository
    extends JpaRepository<PrinterEntity, UUID>
{
    Optional<PrinterEntity> findBySerialNumber(String serialNumber);
}
