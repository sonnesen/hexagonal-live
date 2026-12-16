package com.example.tasks.adapter.forpersistingtasks.jpa;

import com.example.tasks.adapter.forassigningtasks.test.ConcurrentAssignment;
import com.example.tasks.adapter.fornotifyingemployees.mock.NotificationSpy;
import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskAssigner;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.TaskStatus;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import com.example.tasks.hexagon.driven.forpersistingtasks.TaskUpdateConflict;
import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotOpen;
import com.example.tasks.startup.HexagonalLiveApplication;
import com.example.tasks.startup.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    @Test
    void refusesToSaveOverAStaleVersion() {
        TaskId id = new TaskId("T-103");
        tasks.save(Task.open(id, "Revisar a trava otimista"));
        Task first = tasks.findById(id).orElseThrow();
        Task stale = tasks.findById(id).orElseThrow();

        first.assignTo(new EmployeeId("ana"));
        tasks.save(first);
        stale.assignTo(new EmployeeId("bia"));

        assertThatThrownBy(() -> tasks.save(stale)).isInstanceOf(TaskUpdateConflict.class);
        Task stored = tasks.findById(id).orElseThrow();
        assertThat(stored.assignee()).contains(new EmployeeId("ana"));
        assertThat(stored.version().getAsLong()).isGreaterThan(first.version().getAsLong());
    }

    @Test
    void refusesAssignmentWhenAnotherOneWinsTheRaceInPostgres() {
        TaskId id = new TaskId("T-102");
        tasks.save(Task.open(id, "Corrigir a corrida"));
        NotificationSpy notifier = new NotificationSpy();
        ForAssigningTasks racingApp =
                new TaskAssigner(new ConcurrentAssignment(tasks, new EmployeeId("bia")), notifier);

        assertThatThrownBy(() -> racingApp.assign(id, new EmployeeId("ana"))).isInstanceOf(TaskNotOpen.class);
        assertThat(tasks.findById(id).orElseThrow().assignee()).contains(new EmployeeId("bia"));
        assertThat(notifier.notified()).isEmpty();
    }
}
