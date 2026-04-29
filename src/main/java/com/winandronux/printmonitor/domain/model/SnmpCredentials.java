package com.winandronux.printmonitor.domain.model;

public record SnmpCredentials(
    int port,
    String readOnlyCommunity,
    String readWriteCommunity
) {}
