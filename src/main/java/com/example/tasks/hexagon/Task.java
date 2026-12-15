package com.example.tasks.hexagon;

import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotOpen;

import java.util.Objects;
import java.util.Optional;

/** Uma tarefa que um funcionário pode atribuir a outro. */
public class Task {

    private final TaskId id;
    private final String title;
    private TaskStatus status;
    private EmployeeId assignee;

    private Task(TaskId id, String title, TaskStatus status, EmployeeId assignee) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        this.status = Objects.requireNonNull(status, "status");
        this.assignee = assignee;
    }

    /** Cria uma tarefa nova, ainda sem responsável. */
    public static Task open(TaskId id, String title) {
        return new Task(id, title, TaskStatus.OPEN, null);
    }

    /** Reconstrói uma tarefa que já existia, por exemplo lida de um banco. */
    public static Task restore(TaskId id, String title, TaskStatus status, EmployeeId assignee) {
        return new Task(id, title, status, assignee);
    }

    /**
     * Regra de negócio: só uma tarefa OPEN pode ser atribuída.
     *
     * @throws TaskNotOpen se a tarefa já foi atribuída
     */
    public void assignTo(EmployeeId assignee) {
        Objects.requireNonNull(assignee, "assignee");
        if (status != TaskStatus.OPEN) {
            throw new TaskNotOpen(id);
        }
        this.assignee = assignee;
        this.status = TaskStatus.ASSIGNED;
    }

    public TaskId id() {
        return id;
    }

    public String title() {
        return title;
    }

    public TaskStatus status() {
        return status;
    }

    public Optional<EmployeeId> assignee() {
        return Optional.ofNullable(assignee);
    }
}
