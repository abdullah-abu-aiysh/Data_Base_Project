package com.animalrescue.ui;

/**
 * One choice in a combo box that points to another table (a foreign key),
 * for example the animal of a medical record: id = 3, label = "3 - Luna".
 * id = 0 means "nothing chosen" (NULL).
 */
public record Option(int id, String label) {

    @Override
    public String toString() {
        return label;
    }
}
