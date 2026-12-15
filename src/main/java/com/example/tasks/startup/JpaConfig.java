package com.example.tasks.startup;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * A classe principal está em startup, então o Spring Boot procuraria entidades
 * e repositórios só aqui. Este ajuste aponta para o pacote do adaptador JPA.
 */
@Configuration
@Profile("jpa")
@EntityScan("com.example.tasks.adapter.forpersistingtasks.jpa")
@EnableJpaRepositories("com.example.tasks.adapter.forpersistingtasks.jpa")
class JpaConfig {
}
