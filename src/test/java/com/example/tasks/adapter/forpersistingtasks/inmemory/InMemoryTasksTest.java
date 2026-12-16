package com.example.tasks.adapter.forpersistingtasks.inmemory;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.forpersistingtasks.TaskUpdateConflict;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** O dublê em memória segue o mesmo contrato de versão do adaptador JPA. */
class InMemoryTasksTest {

    InMemoryTasks tasks = new InMemoryTasks();
    TaskId id = new TaskId("T-1");

    @Test
    void refusesToSaveOverAStaleVersion() {
        tasks.save(Task.open(id, "Revisar o PR"));
        Task first = tasks.findById(id).orElseThrow();
        Task stale = tasks.findById(id).orElseThrow();

        first.assignTo(new EmployeeId("ana"));
        tasks.save(first);
        stale.assignTo(new EmployeeId("bia"));

        assertThatThrownBy(() -> tasks.save(stale)).isInstanceOf(TaskUpdateConflict.class);
        Task stored = tasks.findById(id).orElseThrow();
        assertThat(stored.assignee()).contains(new EmployeeId("ana"));
        assertThat(stored.version()).hasValue(1);
    }

    @Test
    void newTaskStartsAtVersionZero() {
        assertThat(Task.open(id, "Revisar o PR").version()).isEmpty();

        tasks.save(Task.open(id, "Revisar o PR"));

        assertThat(tasks.findById(id).orElseThrow().version()).hasValue(0);
    }
}
