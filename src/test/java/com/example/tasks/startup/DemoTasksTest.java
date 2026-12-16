package com.example.tasks.startup;

import com.example.tasks.adapter.forpersistingtasks.inmemory.InMemoryTasks;
import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** As tarefas de exemplo não podem apagar o que já está gravado num reinício. */
class DemoTasksTest {

    InMemoryTasks tasks = new InMemoryTasks();
    DemoTasks demoTasks = new DemoTasks(tasks);

    @Test
    void createsTheThreeDemoTasks() {
        demoTasks.run(null);

        assertThat(tasks.findById(new TaskId("T-1"))).isPresent();
        assertThat(tasks.findById(new TaskId("T-2"))).isPresent();
        assertThat(tasks.findById(new TaskId("T-3"))).isPresent();
    }

    @Test
    void restartKeepsTasksThatAlreadyExist() {
        demoTasks.run(null);
        TaskId id = new TaskId("T-1");
        Task task = tasks.findById(id).orElseThrow();
        task.assignTo(new EmployeeId("ana"));
        tasks.save(task);

        demoTasks.run(null);   // reinício com o mesmo repositório

        Task after = tasks.findById(id).orElseThrow();
        assertThat(after.status()).isEqualTo(TaskStatus.ASSIGNED);
        assertThat(after.assignee()).contains(new EmployeeId("ana"));
    }
}
