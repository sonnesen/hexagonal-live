package com.example.tasks.startup;

import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Tarefas de exemplo para a demo. Grava pela porta driven, então funciona
 * igual com o adaptador em memória e com o JPA.
 */
@Component
class DemoTasks implements ApplicationRunner {

    private final ForPersistingTasks tasks;

    DemoTasks(ForPersistingTasks tasks) {
        this.tasks = tasks;
    }

    @Override
    public void run(ApplicationArguments args) {
        tasks.save(Task.open(new TaskId("T-1"), "Revisar o PR"));
        tasks.save(Task.open(new TaskId("T-2"), "Atualizar a documentação"));
        tasks.save(Task.open(new TaskId("T-3"), "Preparar a demo"));
    }
}
