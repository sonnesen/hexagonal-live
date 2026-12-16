package com.example.tasks.startup;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.TaskStatus;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class HexagonalLiveApplicationTests {

    @Autowired
    DemoTasks demoTasks;

    @Autowired
    ForPersistingTasks tasks;

    @Autowired
    ForAssigningTasks app;

    @Test
    void contextLoads() {
    }

    /** Reinício com o PostgreSQL preservado: o DemoTasks roda de novo sobre tarefas que já existem. */
    @Test
    void demoTasksRunAgainWithoutTouchingExistingTasks() {
        TaskId id = new TaskId("T-3");
        app.assign(id, new EmployeeId("ana"));

        demoTasks.run(null);

        assertThat(tasks.findById(id).orElseThrow().status()).isEqualTo(TaskStatus.ASSIGNED);
    }
}
