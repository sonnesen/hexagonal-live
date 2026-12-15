package com.example.tasks.hexagon.driver.forassigningtasks;

import com.example.tasks.hexagon.TaskId;

/** A tarefa pedida não existe. */
public class TaskNotFound extends RuntimeException {

    public TaskNotFound(TaskId id) {
        super("Tarefa " + id + " não encontrada");
    }
}
