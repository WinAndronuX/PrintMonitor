package com.winandronux.printmonitor.infrastructure.adapters.cups;

import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.port.out.Driver;
import com.winandronux.printmonitor.domain.port.out.DriverFactory;
import org.springframework.stereotype.Component;

@Component("cupsDriverFactory")
public class CupsDriverFactory implements DriverFactory {

    @Override
    public Driver getDriver(Printer printer) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException(
            "Unimplemented method 'getDriver'"
        );
    }
}
