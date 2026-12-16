package com.example.tasks.adapter.forassigningtasks.rest;

import com.example.tasks.hexagon.driver.forassigningtasks.ForAssigningTasks;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Só erro de entrada vira 400. Um IllegalArgumentException que nasce dentro do
 * caso de uso é defeito do servidor: não pode virar 400 nem ter a mensagem
 * devolvida ao cliente (fica para o tratamento padrão, 500 sem detalhe).
 */
class TaskAssignmentErrorsTest {

    ForAssigningTasks failingInside = (task, assignee) -> {
        throw new IllegalArgumentException("detalhe interno do servidor");
    };

    MockMvcTester mvc = MockMvcTester.of(List.of(new TaskAssignmentController(failingInside)),
            builder -> builder.setControllerAdvice(new TaskAssignmentErrors()).build());

    @Test
    void illegalArgumentFromInsideTheUseCaseIsNotAClientError() {
        MvcTestResult result = mvc.post().uri("/tasks/{taskId}/assignment", "T-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"assignee\": \"ana\"}")
                .exchange();

        // Sem tratamento no adaptador, quem responde é o padrão do Spring Boot:
        // 500, sem a mensagem (server.error.include-message=never).
        assertThat(result.getUnresolvedException())
                .as("o adaptador REST não deve tratar o erro interno como 400")
                .isNotNull()
                .rootCause()
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("detalhe interno do servidor");
    }
}
