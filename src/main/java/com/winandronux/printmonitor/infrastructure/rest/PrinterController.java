package com.winandronux.printmonitor.infrastructure.rest;

import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.port.in.PrinterManager;
import com.winandronux.printmonitor.infrastructure.rest.dto.PrinterMetricsResponse;
import com.winandronux.printmonitor.infrastructure.rest.dto.PrinterRequest;
import com.winandronux.printmonitor.infrastructure.rest.dto.PrinterResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/printers")
@RequiredArgsConstructor
public class PrinterController {

    private final PrinterManager printerManager;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrinterResponse registerPrinter(
        @Valid @RequestBody PrinterRequest request
    ) {
        return new PrinterResponse(
            printerManager.registerPrinter(request.toDomain())
        );
    }

    @GetMapping
    public List<PrinterResponse> getAllPrinters() {
        return printerManager
            .getAllPrinters()
            .stream()
            .map(PrinterResponse::new)
            .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrinterResponse> getPrinterById(
        @PathVariable UUID id
    ) {
        Printer printer = printerManager.getPrinterById(id);
        if (printer == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new PrinterResponse(printer));
    }

    @GetMapping("/serial/{serial}")
    public ResponseEntity<PrinterResponse> getPrinterBySerialNumber(
        @PathVariable String serial
    ) {
        Printer printer = printerManager.getPrinterBySerialNumber(serial);
        if (printer == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new PrinterResponse(printer));
    }

    @PostMapping("/{id}/refresh")
    public PrinterMetricsResponse refreshMetrics(@PathVariable UUID id) {
        return new PrinterMetricsResponse(printerManager.refreshMetrics(id));
    }
}
