package com.winandronux.printmonitor.infrastructure.adapters.persistence.entities;

import com.winandronux.printmonitor.domain.model.Consumable;
import com.winandronux.printmonitor.domain.model.ConsumableType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsumableEmbeddable {
    @Enumerated(EnumType.STRING)
    private ConsumableType type;
    private String name;
    private double value;

    public static ConsumableEmbeddable fromDomain(Consumable consumable) {
        return ConsumableEmbeddable.builder()
                .type(consumable.type())
                .name(consumable.name())
                .value(consumable.value())
                .build();
    }

    public Consumable toDomain() {
        return new Consumable(type, name, value);
    }
}
