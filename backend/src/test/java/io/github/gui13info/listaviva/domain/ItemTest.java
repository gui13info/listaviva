package io.github.gui13info.listaviva.domain;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class ItemTest {
    private final UUID id = UUID.randomUUID();

    @Test
    void acceptsInclusiveLimitsAfterTrimming() {
        String name = "🍏".repeat(120);
        String unit = "u".repeat(20);
        assertThat(new ShoppingList(id, " " + name + " ").name()).isEqualTo(name);
        var item = new Item(id, name, new BigDecimal("999999999.999"), "\t" + unit + " ");
        assertThat(item.unit()).isEqualTo(unit);
        assertThat(new Item(id, " X ", new BigDecimal("0.001"), "g").name()).isEqualTo("X");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "0.0001", "1000000000", "1.1234", "1.0000"})
    void rejectsInvalidQuantity(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Item(id, "X", new BigDecimal(value), "g"));
    }

    @Test
    void rejectsInvalidFields() {
        assertThatIllegalArgumentException().isThrownBy(() -> new ShoppingList(id, "  "));
        assertThatIllegalArgumentException().isThrownBy(() -> new ShoppingList(id, "x".repeat(121)));
        assertThatIllegalArgumentException().isThrownBy(() -> new Item(id, null, BigDecimal.ONE, "g"));
        assertThatIllegalArgumentException().isThrownBy(() -> new Item(id, "X", null, "g"));
        assertThatIllegalArgumentException().isThrownBy(() -> new Item(id, "X", BigDecimal.ONE, "u".repeat(21)));
    }
}
