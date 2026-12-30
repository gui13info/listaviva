package io.github.gui13info.listaviva.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record Item(UUID id, String name, BigDecimal quantity, String unit) {
    private static final BigDecimal MAX_QUANTITY = new BigDecimal("999999999.999");

    public Item {
        name = ShoppingList.requiredText(name, 120);
        unit = ShoppingList.requiredText(unit, 20);
        if (quantity == null || quantity.signum() <= 0 || quantity.scale() > 3
                || quantity.compareTo(MAX_QUANTITY) > 0) {
            throw new IllegalArgumentException("Quantidade inválida");
        }
    }
}
