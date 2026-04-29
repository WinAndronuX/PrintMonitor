package com.winandronux.printmonitor.infrastructure.rest.dto;

import com.winandronux.printmonitor.domain.model.Consumable;

public record ConsumableDTO(
    String type,
    String name,
    double value
) {
    public ConsumableDTO(Consumable consumable) {
        this(
            consumable.type().toString(),
            consumable.name(),
            consumable.value()
        );
    }
}
