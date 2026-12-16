package com.example.tasks.hexagon;

import com.example.tasks.hexagon.driven.fornotifyingemployees.ForNotifyingEmployees;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import com.example.tasks.hexagon.driven.forpersistingtasks.TaskUpdateConflict;
import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotFound;
import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotOpen;

import java.util.Objects;

/**
 * O hexágono: implementa a porta driver e recebe as portas driven no
 * construtor. Não sabe quem o aciona nem quais adaptadores estão do outro lado.
 */
public class TaskAssigner implements ForAssigningTasks {

    private final ForPersistingTasks tasks;
    private final ForNotifyingEmployees notifier;

    public TaskAssigner(ForPersistingTasks tasks, ForNotifyingEmployees notifier) {
        this.tasks = Objects.requireNonNull(tasks, "tasks");
        this.notifier = Objects.requireNonNull(notifier, "notifier");
    }

    @Override
    public void assign(TaskId id, EmployeeId assignee) {
        Task task = tasks.findById(id).orElseThrow(() -> new TaskNotFound(id));
        task.assignTo(assignee);   // só OPEN → ASSIGNED, senão TaskNotOpen
        try {
            tasks.save(task);
        } catch (TaskUpdateConflict e) {
            // Outra operação gravou a tarefa depois da leitura. A única mudança
            // possível é OPEN → ASSIGNED: a tarefa já não está aberta.
            throw new TaskNotOpen(id, e);
        }
        notifier.notifyAssignment(assignee, id);
    }
}
