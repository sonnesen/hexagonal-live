package com.example.tasks.adapter.forpersistingtasks.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/** Repositório do Spring Data: detalhe interno do adaptador JPA. */
interface TaskEntityRepository extends JpaRepository<TaskEntity, String> {
}
