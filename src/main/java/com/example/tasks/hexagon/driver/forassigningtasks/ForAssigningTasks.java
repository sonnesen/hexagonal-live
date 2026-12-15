package com.example.tasks.hexagon.driver.forassigningtasks;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.TaskId;

/**
 * Porta driver "for assigning tasks": a API que os funcionários (pela web)
 * e os testes usam para atribuir tarefas.
 */
public interface ForAssigningTasks {

    /**
     * Atribui uma tarefa aberta a um funcionário e o avisa.
     *
     * @throws TaskNotFound se a tarefa não existe
     * @throws TaskNotOpen se a tarefa não está OPEN
     */
    void assign(TaskId task, EmployeeId assignee);
}
