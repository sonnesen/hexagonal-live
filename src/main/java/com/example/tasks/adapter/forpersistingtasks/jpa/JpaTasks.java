package com.example.tasks.adapter.forpersistingtasks.jpa;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import org.springframework.context.annotation.Profile;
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
        repository.save(toEntity(task));
    }

    private static Task toTask(TaskEntity entity) {
        EmployeeId assignee = entity.assignee() == null ? null : new EmployeeId(entity.assignee());
        return Task.restore(new TaskId(entity.id()), entity.title(), entity.status(), assignee);
    }

    private static TaskEntity toEntity(Task task) {
        return new TaskEntity(task.id().value(), task.title(), task.status(),
                task.assignee().map(EmployeeId::value).orElse(null));
    }
}
