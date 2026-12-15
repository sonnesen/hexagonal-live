package com.example.tasks.adapter.forpersistingtasks.jpa;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.TaskStatus;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import com.example.tasks.startup.HexagonalLiveApplication;
import com.example.tasks.startup.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Estágio S4: testes + hexágono real + adaptador driven real (PostgreSQL
 * num contêiner do Testcontainers).
 */
@SpringBootTest(classes = HexagonalLiveApplication.class)
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("jpa")
class JpaTasksTest {

    @Autowired
    ForPersistingTasks tasks;

    @Autowired
    ForAssigningTasks app;

    @Test
    void usesTheJpaAdapter() {
        assertThat(tasks).isInstanceOf(JpaTasks.class);
    }

    @Test
    void savesAndReadsBackATask() {
        TaskId id = new TaskId("T-100");
        tasks.save(Task.open(id, "Escrever o README"));

        Task found = tasks.findById(id).orElseThrow();
        assertThat(found.title()).isEqualTo("Escrever o README");
        assertThat(found.status()).isEqualTo(TaskStatus.OPEN);
        assertThat(found.assignee()).isEmpty();
    }

    @Test
    void assignmentIsStoredInPostgres() {
        TaskId id = new TaskId("T-101");
        tasks.save(Task.open(id, "Revisar a migração"));

        app.assign(id, new EmployeeId("ana"));

        Task found = tasks.findById(id).orElseThrow();
        assertThat(found.status()).isEqualTo(TaskStatus.ASSIGNED);
        assertThat(found.assignee()).contains(new EmployeeId("ana"));
    }
}
