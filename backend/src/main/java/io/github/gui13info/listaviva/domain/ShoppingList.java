package io.github.gui13info.listaviva.domain;

import java.util.UUID;

public record ShoppingList(UUID id, String name) {
    public ShoppingList {
        name = requiredText(name, 120);
    }

    static String requiredText(String value, int limit) {
        String text = value == null ? "" : value.strip();
        if (text.isEmpty() || text.indexOf(0) >= 0 || text.codePointCount(0, text.length()) > limit) {
            throw new IllegalArgumentException("Texto inválido");
        }
        return text;
    }
}
