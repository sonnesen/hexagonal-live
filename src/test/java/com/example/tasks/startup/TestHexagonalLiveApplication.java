package com.example.tasks.startup;

import org.springframework.boot.SpringApplication;

/** Roda a aplicação localmente com o PostgreSQL do Testcontainers. */
public class TestHexagonalLiveApplication {

    public static void main(String[] args) {
        SpringApplication.from(HexagonalLiveApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
