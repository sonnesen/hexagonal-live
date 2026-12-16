package com.example.tasks.hexagon;

import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotOpen;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;

/** Uma tarefa que um funcionário pode atribuir a outro. */
public class Task {

    private final TaskId id;
    private final String title;
    private TaskStatus status;
    private EmployeeId assignee;
    private final Long version;   // null: tarefa nova, ainda não gravada

    private Task(TaskId id, String title, TaskStatus status, EmployeeId assignee, Long version) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        this.status = Objects.requireNonNull(status, "status");
        this.assignee = assignee;
        this.version = version;
    }

    /** Cria uma tarefa nova, ainda sem responsável. */
    public static Task open(TaskId id, String title) {
        return new Task(id, title, TaskStatus.OPEN, null, null);
    }

    /**
     * Reconstrói uma tarefa que já existia, por exemplo lida de um banco.
     *
     * @param version versão gravada quando a tarefa foi lida; o repositório a
     *                usa para recusar uma gravação feita sobre dados velhos
     */
    public static Task restore(TaskId id, String title, TaskStatus status, EmployeeId assignee, long version) {
        return new Task(id, title, status, assignee, version);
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

    /** Versão de quando a tarefa foi lida; vazia numa tarefa nova. */
    public OptionalLong version() {
        return version == null ? OptionalLong.empty() : OptionalLong.of(version);
    }
}
