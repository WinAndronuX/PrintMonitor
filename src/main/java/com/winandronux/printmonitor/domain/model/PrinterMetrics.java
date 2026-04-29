package com.winandronux.printmonitor.domain.model;

import java.time.LocalDateTime;
import java.util.List;

public record PrinterMetrics(
    LocalDateTime timestamp,
    PrinterStatus status,
    List<Consumable> consumables,
    List<PrinterAlert> alerts
) {}
