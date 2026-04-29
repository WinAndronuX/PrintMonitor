package com.winandronux.printmonitor.domain.exception;

public class UsupportedPrinterFeatureException extends RuntimeException {

    public UsupportedPrinterFeatureException(String feature) {
        super(feature + " feature not supported for this device");
    }
}
