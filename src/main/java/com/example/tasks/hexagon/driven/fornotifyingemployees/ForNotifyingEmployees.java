package com.example.tasks.hexagon.driven.fornotifyingemployees;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.TaskId;

/**
 * Porta driven "for notifying employees". O ator do outro lado é um recipient:
 * a aplicação só envia, não lê nada de volta.
 */
public interface ForNotifyingEmployees {

    void notifyAssignment(EmployeeId assignee, TaskId task);
}
