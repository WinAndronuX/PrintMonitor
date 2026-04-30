package com.winandronux.printmonitor.infrastructure.adapters.snmp;

import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.model.PrinterBrand;
import com.winandronux.printmonitor.domain.port.out.Driver;
import com.winandronux.printmonitor.domain.port.out.DriverFactory;
import com.winandronux.printmonitor.infrastructure.adapters.snmp.drivers.*;
import org.springframework.stereotype.Component;

@Component("snmpDriverFactory")
public class SnmpDriverFactory implements DriverFactory {

    @Override
    public Driver getDriver(Printer printer) {
        Driver driver;

        switch (printer.brand()) {
            case PrinterBrand.HP:
                driver = new HP(printer);
                break;
            case PrinterBrand.EPSON:
                driver = new Epson(printer);
                break;
            case PrinterBrand.BROTHER:
                driver = new Brother(printer);
                break;
            default:
                driver = new BaseDriver(printer);
                break;
        }

        return driver;
    }
}
