package com.example.tasks.adapter.fornotifyingemployees.mock;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.fornotifyingemployees.ForNotifyingEmployees;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Adaptador driven mock: em vez de mandar e-mail, registra quem foi avisado.
 * O adaptador de e-mail (SMTP) é o exercício pós-live.
 */
public class NotificationSpy implements ForNotifyingEmployees {

    private final List<EmployeeId> notified = new CopyOnWriteArrayList<>();

    @Override
    public void notifyAssignment(EmployeeId assignee, TaskId task) {
        notified.add(assignee);
    }

    /** Funcionários avisados, na ordem em que foram avisados. */
    public List<EmployeeId> notified() {
        return List.copyOf(notified);
    }
}
