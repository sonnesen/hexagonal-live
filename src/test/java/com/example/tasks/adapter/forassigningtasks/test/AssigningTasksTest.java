package com.example.tasks.adapter.forassigningtasks.test;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.HardCodedTaskAssigner;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotOpen;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Adaptador driver de teste: o primeiro usuário da aplicação. */
class AssigningTasksTest {

    ForAssigningTasks app = new HardCodedTaskAssigner();   // S1: hexágono com respostas fixas

    @Test
    void assignsAnOpenTask() {
        assertThatCode(() -> app.assign(new TaskId("T-1"), new EmployeeId("ana")))
                .doesNotThrowAnyException();
    }

    @Test
    void refusesToAssignTaskThatIsNotOpen() {
        assertThatThrownBy(() -> app.assign(new TaskId("T-2"), new EmployeeId("ana")))
                .isInstanceOf(TaskNotOpen.class);
    }
}
