package com.example.tasks.hexagon.driver.forassigningtasks;

import com.example.tasks.hexagon.TaskId;

/** Só uma tarefa OPEN pode ser atribuída. */
public class TaskNotOpen extends RuntimeException {

    public TaskNotOpen(TaskId id) {
        super("Tarefa " + id + " não está aberta");
    }

    public TaskNotOpen(TaskId id, Throwable cause) {
        super("Tarefa " + id + " não está aberta", cause);
    }
}
