package com.example.tasks.startup;

import com.example.tasks.hexagon.TaskAssigner;
import com.example.tasks.hexagon.driven.fornotifyingemployees.ForNotifyingEmployees;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Composition Root: entrega ao hexágono os adaptadores driven escolhidos
 * (pelo profile) e expõe a porta driver para os adaptadores driver.
 * O hexágono continua sem nenhuma anotação.
 */
@Configuration
class HexagonConfig {

    @Bean
    ForAssigningTasks forAssigningTasks(ForPersistingTasks tasks,
                                        ForNotifyingEmployees notifier) {
        return new TaskAssigner(tasks, notifier);
    }
}
