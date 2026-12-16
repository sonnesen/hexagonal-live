package com.example.tasks.hexagon.driven.forpersistingtasks;

import com.example.tasks.hexagon.TaskId;

/** A tarefa foi gravada por outra operação depois de ter sido lida. */
public class TaskUpdateConflict extends RuntimeException {

    public TaskUpdateConflict(TaskId id) {
        super("Tarefa " + id + " foi alterada por outra operação");
    }

    public TaskUpdateConflict(TaskId id, Throwable cause) {
        super("Tarefa " + id + " foi alterada por outra operação", cause);
    }
}
