package com.winandronux.printmonitor.domain.port.out;

import com.winandronux.printmonitor.domain.model.Printer;

public interface DriverFactory {
    Driver getDriver(Printer printer);
}
