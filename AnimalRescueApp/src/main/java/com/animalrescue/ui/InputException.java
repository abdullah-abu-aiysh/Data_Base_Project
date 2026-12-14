package com.animalrescue.ui;

import java.awt.Component;

/**
 * Thrown by {@link FormUtils} when a field has an invalid value.
 * Carries the field so the screen can put the cursor back on it.
 */
public class InputException extends Exception {

    private final transient Component field;

    public InputException(String message, Component field) {
        super(message);
        this.field = field;
    }

    public Component getField() {
        return field;
    }
}
