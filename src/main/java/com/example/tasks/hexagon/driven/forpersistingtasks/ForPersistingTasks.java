package com.example.tasks.hexagon.driven.forpersistingtasks;

import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;

import java.util.Optional;

/**
 * Porta driven "for persisting tasks". O ator do outro lado é um repository:
 * a aplicação grava e também lê dele.
 */
public interface ForPersistingTasks {

    Optional<Task> findById(TaskId id);

    void save(Task task);
}
