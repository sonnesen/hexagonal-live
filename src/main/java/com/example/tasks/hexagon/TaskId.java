package com.example.tasks.hexagon;

import java.util.Objects;

/** Identificador de uma tarefa. */
public record TaskId(String value) {

    public TaskId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("TaskId não pode ser vazio");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
