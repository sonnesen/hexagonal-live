package com.example.tasks.adapter.forpersistingtasks.inmemory;

import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador driven em memória: o dublê de teste do banco ("mock database"
 * no artigo de Cockburn). Guarda cópias, como um banco faria.
 * Ativo no profile inmemory.
 */
@Component
@Profile("inmemory")
public class InMemoryTasks implements ForPersistingTasks {

    private final Map<TaskId, Task> tasks = new ConcurrentHashMap<>();

    @Override
    public Optional<Task> findById(TaskId id) {
        return Optional.ofNullable(tasks.get(id)).map(InMemoryTasks::copy);
    }

    @Override
    public void save(Task task) {
        tasks.put(task.id(), copy(task));
    }

    private static Task copy(Task task) {
        return Task.restore(task.id(), task.title(), task.status(), task.assignee().orElse(null));
    }
}
