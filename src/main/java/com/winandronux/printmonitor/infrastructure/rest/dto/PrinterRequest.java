package com.winandronux.printmonitor.infrastructure.rest.dto;

import com.winandronux.printmonitor.domain.model.PrinterBrand;
import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.model.SnmpCredentials;
import jakarta.validation.constraints.*;

public record PrinterRequest(
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @NotBlank(message = "IP Address is required")
    @Pattern(
        regexp = "^((25[0-5]|(2[0-4]|1\\d|[1-9]|)\\d)\\.?\\b){4}$|^([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$",
        message = "Must be a valid IPv4 address or hostname"
    )
    String ipAddress,

    @NotNull(message = "Brand is required")
    PrinterBrand brand,

    @Min(value = 1, message = "Port must be at least 1")
    @Max(value = 65535, message = "Port must be at most 65535")
    int snmpPort,

    @NotBlank(message = "Read-only community is required")
    String readOnlyCommunity,

    String readWriteCommunity
) {
    public Printer toDomain() {
        return new Printer(
            null,
            name,
            ipAddress,
            brand,
            null,
            null,
            new SnmpCredentials(
                snmpPort,
                readOnlyCommunity,
                readWriteCommunity
            )
        );
    }
}
