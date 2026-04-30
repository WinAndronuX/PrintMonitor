package com.winandronux.printmonitor.infrastructure.adapters.persistence.entities;

import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.model.PrinterBrand;
import com.winandronux.printmonitor.domain.model.SnmpCredentials;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "printers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrinterEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;
    private String ipAddress;

    @Enumerated(EnumType.STRING)
    private PrinterBrand brand;

    private String model;
    private String serialNumber;

    private int snmpPort;
    private String snmpReadOnlyCommunity;
    private String snmpReadWriteCommunity;

    public static PrinterEntity fromDomain(Printer printer) {
        return PrinterEntity
            .builder()
            .id(printer.id())
            .name(printer.name())
            .ipAddress(printer.ipAddress())
            .brand(printer.brand())
            .model(printer.model())
            .serialNumber(printer.serialNumber())
            .snmpPort(printer.snmp() != null ? printer.snmp().port() : 161)
            .snmpReadOnlyCommunity(
                printer.snmp() != null
                    ? printer.snmp().readOnlyCommunity()
                    : "public"
            )
            .snmpReadWriteCommunity(
                printer.snmp() != null
                    ? printer.snmp().readWriteCommunity()
                    : "private"
            )
            .build();
    }

    public Printer toDomain() {
        return new Printer(
            id,
            name,
            ipAddress,
            brand,
            model,
            serialNumber,
            new SnmpCredentials(
                snmpPort,
                snmpReadOnlyCommunity,
                snmpReadWriteCommunity
            )
        );
    }
}
