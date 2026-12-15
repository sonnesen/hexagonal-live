package com.example.tasks.startup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada. Fica no pacote startup, o Composition Root: o único lugar
 * que conhece o hexágono e todos os adaptadores.
 *
 * <p>Como esta classe não está no pacote raiz, o scan precisa ser apontado
 * para {@code com.example.tasks}.
 */
@SpringBootApplication(scanBasePackages = "com.example.tasks")
public class HexagonalLiveApplication {

    public static void main(String[] args) {
        SpringApplication.run(HexagonalLiveApplication.class, args);
    }
}
