package com.example.tasks.adapter.fornotifyingemployees.mock;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.fornotifyingemployees.ForNotifyingEmployees;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Adaptador driven mock: em vez de mandar e-mail, registra (e loga) quem foi
 * avisado. O adaptador de e-mail (SMTP) é o exercício pós-live.
 */
@Component
public class NotificationSpy implements ForNotifyingEmployees {

    private static final Logger log = LoggerFactory.getLogger(NotificationSpy.class);

    private final List<EmployeeId> notified = new CopyOnWriteArrayList<>();

    @Override
    public void notifyAssignment(EmployeeId assignee, TaskId task) {
        notified.add(assignee);
        log.info("[mock] {} foi avisado(a): a tarefa {} agora é sua", assignee, task);
    }

    /** Funcionários avisados, na ordem em que foram avisados. */
    public List<EmployeeId> notified() {
        return List.copyOf(notified);
    }
}
