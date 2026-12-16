package com.example.tasks.adapter.forassigningtasks.rest;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador driver REST: traduz HTTP em chamadas à porta ForAssigningTasks.
 * Conhece a porta, nunca a implementação.
 */
@RestController
class TaskAssignmentController {

    private final ForAssigningTasks forAssigningTasks;

    TaskAssignmentController(ForAssigningTasks forAssigningTasks) {
        this.forAssigningTasks = forAssigningTasks;
    }

    /** POST /tasks/T-1/assignment com {"assignee": "ana"} → 204. */
    @PostMapping("/tasks/{taskId}/assignment")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void assign(@PathVariable String taskId, @RequestBody AssignmentRequest request) {
        forAssigningTasks.assign(new TaskId(taskId), request.toEmployeeId());
    }

    record AssignmentRequest(String assignee) {

        /** Campo ausente ou null no JSON é erro do cliente (400), não do hexágono. */
        EmployeeId toEmployeeId() {
            if (assignee == null) {
                throw new IllegalArgumentException("assignee é obrigatório");
            }
            return new EmployeeId(assignee);
        }
    }
}
