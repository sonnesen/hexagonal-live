package com.example.tasks.adapter.forpersistingtasks.jpa;

import com.example.tasks.hexagon.TaskStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Modelo de persistência. Fica no adaptador: o Task do hexágono não conhece JPA.
 */
@Entity
@Table(name = "tasks")
class TaskEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    private String assignee;

    /** Trava otimista: null numa tarefa nova; o Hibernate recusa gravar sobre uma versão velha. */
    @Version
    private Long version;

    protected TaskEntity() {
    }

    TaskEntity(String id, String title, TaskStatus status, String assignee, Long version) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.assignee = assignee;
        this.version = version;
    }

    String id() {
        return id;
    }

    String title() {
        return title;
    }

    TaskStatus status() {
        return status;
    }

    String assignee() {
        return assignee;
    }

    Long version() {
        return version;
    }
}
