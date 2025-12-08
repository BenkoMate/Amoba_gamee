package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum Symbol {
    EMPTY('.'),
    X('X'), // Humán
    O('O'); // Gép

    private final char character;

    @Override
    public String toString() {
        return String.valueOf(character);
    }
}