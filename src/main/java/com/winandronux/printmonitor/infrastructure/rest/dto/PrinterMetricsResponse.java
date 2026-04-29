package com.winandronux.printmonitor.infrastructure.rest.dto;

import com.winandronux.printmonitor.domain.model.PrinterMetrics;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record PrinterMetricsResponse(
    LocalDateTime timestamp,
    String status,
    List<ConsumableDTO> consumables,
    List<String> alerts
) {
    public PrinterMetricsResponse(PrinterMetrics metrics) {
        this(
            metrics.timestamp(),
            metrics.status().toString(),
            metrics.consumables()
                .stream()
                .map(ConsumableDTO::new)
                .collect(Collectors.toList()),
            metrics.alerts()
                .stream()
                .map(Object::toString)
                .collect(Collectors.toList())
        );
    }
}
