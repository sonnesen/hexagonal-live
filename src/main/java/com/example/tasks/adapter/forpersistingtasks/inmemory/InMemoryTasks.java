package com.example.tasks.adapter.forpersistingtasks.inmemory;

import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import com.example.tasks.hexagon.driven.forpersistingtasks.TaskUpdateConflict;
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
        return Optional.ofNullable(tasks.get(id)).map(stored -> copy(stored, stored.version().getAsLong()));
    }

    /** Como o @Version do JPA: grava só se a versão lida ainda é a guardada (compute é atômico por id). */
    @Override
    public void save(Task task) {
        tasks.compute(task.id(), (id, stored) -> {
            if (task.version().isPresent()
                    && (stored == null || stored.version().getAsLong() != task.version().getAsLong())) {
                throw new TaskUpdateConflict(id);
            }
            long next = stored == null ? 0 : stored.version().getAsLong() + 1;
            return copy(task, next);
        });
    }

    private static Task copy(Task task, long version) {
        return Task.restore(task.id(), task.title(), task.status(), task.assignee().orElse(null), version);
    }
}
