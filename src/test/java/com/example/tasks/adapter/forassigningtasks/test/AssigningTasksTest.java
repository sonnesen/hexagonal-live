package com.example.tasks.adapter.forassigningtasks.test;

import com.example.tasks.adapter.fornotifyingemployees.mock.NotificationSpy;
import com.example.tasks.adapter.forpersistingtasks.inmemory.InMemoryTasks;
import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskAssigner;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.TaskStatus;
import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotFound;
import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotOpen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Adaptador driver de teste: o primeiro usuário da aplicação.
 * Estágio S2: testes + hexágono real + dublês. Sem Spring, sem banco, sem rede.
 */
class AssigningTasksTest {

    InMemoryTasks tasks = new InMemoryTasks();                    // dublê driven
    NotificationSpy notifier = new NotificationSpy();             // dublê driven
    ForAssigningTasks app = new TaskAssigner(tasks, notifier);    // montagem com new

    TaskId taskId = new TaskId("T-1");
    EmployeeId ana = new EmployeeId("ana");
    EmployeeId bia = new EmployeeId("bia");

    @BeforeEach
    void openTask() {
        tasks.save(Task.open(taskId, "Revisar o PR"));
    }

    @Test
    void notifiesAssigneeWhenOpenTaskIsAssigned() {
        app.assign(taskId, ana);

        assertThat(notifier.notified()).containsExactly(ana);
    }

    @Test
    void recordsTheAssignee() {
        app.assign(taskId, ana);

        Task saved = tasks.findById(taskId).orElseThrow();
        assertThat(saved.status()).isEqualTo(TaskStatus.ASSIGNED);
        assertThat(saved.assignee()).contains(ana);
    }

    @Test
    void refusesToAssignTaskThatIsNotOpen() {
        app.assign(taskId, ana);

        assertThatThrownBy(() -> app.assign(taskId, bia)).isInstanceOf(TaskNotOpen.class);
        assertThat(notifier.notified()).containsExactly(ana);
    }

    @Test
    void refusesAssignmentWhenAnotherOneWinsTheRace() {
        ForAssigningTasks racingApp = new TaskAssigner(new ConcurrentAssignment(tasks, bia), notifier);

        assertThatThrownBy(() -> racingApp.assign(taskId, ana)).isInstanceOf(TaskNotOpen.class);
        assertThat(tasks.findById(taskId).orElseThrow().assignee()).contains(bia);
        assertThat(notifier.notified()).isEmpty();
    }

    @Test
    void refusesToAssignUnknownTask() {
        assertThatThrownBy(() -> app.assign(new TaskId("T-404"), ana)).isInstanceOf(TaskNotFound.class);
        assertThat(notifier.notified()).isEmpty();
    }
}
