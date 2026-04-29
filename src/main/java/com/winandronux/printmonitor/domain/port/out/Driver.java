package com.winandronux.printmonitor.domain.port.out;

import com.winandronux.printmonitor.domain.model.Consumable;
import com.winandronux.printmonitor.domain.model.PrinterAlert;
import com.winandronux.printmonitor.domain.model.PrinterStatus;
import java.util.List;
import java.util.Optional;

public interface Driver {
    Optional<String> getModel();
    Optional<String> getSerialNumber();

    Optional<PrinterStatus> getStatus();

    List<Consumable> getConsumables();
    List<PrinterAlert> getAlerts();
}
