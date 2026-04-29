package com.winandronux.printmonitor.domain.model;

import java.util.UUID;

public record Printer(
    UUID id,
    String name,
    String ipAddress,
    PrinterBrand brand,
    String model,
    String serialNumber,

    SnmpCredentials snmp
) {}
