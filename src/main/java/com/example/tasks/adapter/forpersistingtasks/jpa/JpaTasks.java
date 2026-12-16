package com.example.tasks.adapter.forpersistingtasks.jpa;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import com.example.tasks.hexagon.driven.forpersistingtasks.TaskUpdateConflict;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador driven real: implementa ForPersistingTasks com Spring Data JPA
 * sobre PostgreSQL e faz o mapeamento entre Task e TaskEntity.
 * Ativo no profile jpa.
 */
@Component
@Profile("jpa")
class JpaTasks implements ForPersistingTasks {

    private final TaskEntityRepository repository;

    JpaTasks(TaskEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Task> findById(TaskId id) {
        return repository.findById(id.value()).map(JpaTasks::toTask);
    }

    @Override
    public void save(Task task) {
        try {
            repository.save(toEntity(task));
        } catch (OptimisticLockingFailureException e) {
            throw new TaskUpdateConflict(task.id(), e);
        }
    }

    private static Task toTask(TaskEntity entity) {
        EmployeeId assignee = entity.assignee() == null ? null : new EmployeeId(entity.assignee());
        return Task.restore(new TaskId(entity.id()), entity.title(), entity.status(), assignee, entity.version());
    }

    private static TaskEntity toEntity(Task task) {
        Long version = task.version().isPresent() ? task.version().getAsLong() : null;
        return new TaskEntity(task.id().value(), task.title(), task.status(),
                task.assignee().map(EmployeeId::value).orElse(null), version);
    }
}
