package com.example.tasks.startup;

import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Tarefas de exemplo para a demo. Grava pela porta driven, então funciona
 * igual com o adaptador em memória e com o JPA. Só cria as que ainda não
 * existem: num reinício com o banco preservado, nada é sobrescrito.
 */
@Component
class DemoTasks implements ApplicationRunner {

    private final ForPersistingTasks tasks;

    DemoTasks(ForPersistingTasks tasks) {
        this.tasks = tasks;
    }

    @Override
    public void run(ApplicationArguments args) {
        createIfMissing("T-1", "Revisar o PR");
        createIfMissing("T-2", "Atualizar a documentação");
        createIfMissing("T-3", "Preparar a demo");
    }

    private void createIfMissing(String id, String title) {
        TaskId taskId = new TaskId(id);
        if (tasks.findById(taskId).isEmpty()) {
            tasks.save(Task.open(taskId, title));
        }
    }
}
