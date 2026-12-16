package com.example.tasks.adapter.forassigningtasks.rest;

import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotFound;
import com.example.tasks.hexagon.driver.forassigningtasks.TaskNotOpen;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Traduz as exceções da porta driver em respostas HTTP (RFC 9457). */
@RestControllerAdvice(assignableTypes = TaskAssignmentController.class)
class TaskAssignmentErrors {

    @ExceptionHandler
    ProblemDetail notFound(TaskNotFound e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail notOpen(TaskNotOpen e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /** Só a entrada HTTP inválida; outros erros ficam para o tratamento padrão (500). */
    @ExceptionHandler
    ProblemDetail invalid(InvalidInput e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
