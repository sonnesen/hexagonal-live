package com.example.tasks.hexagon;

import java.util.Objects;

/** Identificador de um funcionário. */
public record EmployeeId(String value) {

    public EmployeeId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("EmployeeId não pode ser vazio");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
