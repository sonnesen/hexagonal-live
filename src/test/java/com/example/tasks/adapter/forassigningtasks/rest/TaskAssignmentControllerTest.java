package com.example.tasks.adapter.forassigningtasks.rest;

import com.example.tasks.adapter.fornotifyingemployees.mock.NotificationSpy;
import com.example.tasks.hexagon.EmployeeId;
import com.example.tasks.startup.HexagonalLiveApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Estágio S3: driver real (REST) + hexágono real + dublês driven.
 * Roda sem banco e sem Docker.
 */
@SpringBootTest(classes = HexagonalLiveApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("inmemory")
class TaskAssignmentControllerTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    NotificationSpy notifier;

    @Test
    void assignsAnOpenTaskAndRefusesTheSecondAssignment() {
        assertThat(assign("T-1", "ana")).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(notifier.notified()).contains(new EmployeeId("ana"));

        assertThat(assign("T-1", "bia")).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void answers404ForUnknownTask() {
        assertThat(assign("T-404", "ana")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void answers400ForBlankAssignee() {
        assertThat(assign("T-2", " ")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void answers400ForBlankTaskId() {
        assertThat(assign(" ", "ana")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void answers400ForMissingAssignee() {
        assertThat(assignWithBody("T-2", "{}")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void answers400ForNullAssignee() {
        assertThat(assignWithBody("T-2", "{\"assignee\": null}")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MockMvcTester.MockMvcRequestBuilder assign(String taskId, String assignee) {
        return assignWithBody(taskId, "{\"assignee\": \"" + assignee + "\"}");
    }

    private MockMvcTester.MockMvcRequestBuilder assignWithBody(String taskId, String body) {
        return mvc.post().uri("/tasks/{taskId}/assignment", taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }
}
