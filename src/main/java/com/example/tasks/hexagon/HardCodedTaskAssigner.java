package com.example.tasks.hexagon;

import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotOpen;

/**
 * Estágio S1: um hexágono com respostas fixas, só para os testes terem
 * alguém do outro lado da porta driver. Será trocado pelo hexágono real no S2.
 */
public class HardCodedTaskAssigner implements ForAssigningTasks {

    private static final TaskId ALREADY_ASSIGNED = new TaskId("T-2");

    @Override
    public void assign(TaskId task, EmployeeId assignee) {
        if (ALREADY_ASSIGNED.equals(task)) {
            throw new TaskNotOpen(task);
        }
    }
}
