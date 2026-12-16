package com.example.tasks.adapter.forassigningtasks.test;

import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.hexagon.Task;
import com.example.tasks.hexagon.TaskId;
import com.example.tasks.hexagon.driven.forpersistingtasks.ForPersistingTasks;

import java.util.Optional;

/**
 * Dublê que simula uma corrida sem threads: na primeira leitura, outra
 * requisição atribui a mesma tarefa a {@code other} e grava antes de quem leu.
 */
public class ConcurrentAssignment implements ForPersistingTasks {

    private final ForPersistingTasks delegate;
    private final EmployeeId other;
    private boolean raced;

    public ConcurrentAssignment(ForPersistingTasks delegate, EmployeeId other) {
        this.delegate = delegate;
        this.other = other;
    }

    @Override
    public Optional<Task> findById(TaskId id) {
        Optional<Task> read = delegate.findById(id);
        if (!raced) {
            raced = true;
            Task winner = delegate.findById(id).orElseThrow();
            winner.assignTo(other);
            delegate.save(winner);
        }
        return read;
    }

    @Override
    public void save(Task task) {
        delegate.save(task);
    }
}
