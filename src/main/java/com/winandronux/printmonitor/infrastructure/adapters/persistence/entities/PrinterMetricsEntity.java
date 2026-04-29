package com.winandronux.printmonitor.infrastructure.adapters.persistence.entities;

import com.winandronux.printmonitor.domain.model.PrinterAlert;
import com.winandronux.printmonitor.domain.model.PrinterMetrics;
import com.winandronux.printmonitor.domain.model.PrinterStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "printer_metrics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrinterMetricsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID printerId;

    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    private PrinterStatus status;

    @ElementCollection
    @CollectionTable(
        name = "printer_consumables",
        joinColumns = @JoinColumn(name = "metrics_id")
    )
    private List<ConsumableEmbeddable> consumables;

    @ElementCollection
    @CollectionTable(
        name = "printer_alerts",
        joinColumns = @JoinColumn(name = "metrics_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "alert")
    private List<PrinterAlert> alerts;

    public static PrinterMetricsEntity fromDomain(
        UUID printerId,
        PrinterMetrics metrics
    ) {
        return PrinterMetricsEntity
            .builder()
            .printerId(printerId)
            .timestamp(metrics.timestamp())
            .status(metrics.status())
            .consumables(
                metrics
                    .consumables()
                    .stream()
                    .map(ConsumableEmbeddable::fromDomain)
                    .collect(Collectors.toList())
            )
            .alerts(metrics.alerts())
            .build();
    }

    public PrinterMetrics toDomain() {
        return new PrinterMetrics(
            timestamp,
            status,
            consumables
                .stream()
                .map(ConsumableEmbeddable::toDomain)
                .collect(Collectors.toList()),
            alerts
        );
    }
}
