# Arquitetura Hexagonal com Spring Boot — live hands-on

Aplicação de atribuição de tarefas construída no padrão Ports and Adapters
(Alistair Cockburn, 2005), seguindo a abordagem de Juan Manuel Garrido de Paz.

Funcionários atribuem tarefas uns aos outros. Só uma tarefa `OPEN` pode ser
atribuída, e quem recebe a tarefa é avisado.

Stack: Java 25 · Spring Boot 4.2.0 · PostgreSQL (Docker Compose / Testcontainers) · ArchUnit.

## Pré-requisitos

- JDK 25 (com [SDKMAN!](https://sdkman.io), `sdk env install` instala a versão do `.sdkmanrc`)
- Docker (o profile `jpa` e os testes do adaptador JPA usam PostgreSQL em contêiner)

## Como rodar

```bash
./mvnw test                                  # todos os testes (precisa do Docker)
./mvnw spring-boot:run                       # profile jpa: sobe o PostgreSQL do compose.yaml
./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory   # sem banco e sem Docker
```

A aplicação grava três tarefas de exemplo na inicialização: `T-1`, `T-2` e `T-3`.

```bash
# 204: tarefa atribuída; o adaptador mock registra o aviso no log
curl -i -X POST localhost:8080/tasks/T-1/assignment \
     -H 'Content-Type: application/json' -d '{"assignee": "ana"}'

# 409: a tarefa já não está OPEN
curl -i -X POST localhost:8080/tasks/T-1/assignment \
     -H 'Content-Type: application/json' -d '{"assignee": "bia"}'

# 404: tarefa inexistente
curl -i -X POST localhost:8080/tasks/T-404/assignment \
     -H 'Content-Type: application/json' -d '{"assignee": "ana"}'
```

## Portas e adaptadores

| Porta | Lado | Adaptadores |
|---|---|---|
| `ForAssigningTasks` | driver | `rest` (controller), `test` (JUnit) |
| `ForPersistingTasks` | driven (repository) | `inmemory` (dublê), `jpa` (PostgreSQL) |
| `ForNotifyingEmployees` | driven (recipient) | `mock` (dublê); `email` é o exercício |

```
com.example.tasks
├── hexagon/     Java puro: portas, Task, TaskAssigner
├── adapter/     um pacote por porta e por tecnologia
└── startup/     Composition Root: @SpringBootApplication e a montagem do hexágono
```

O teste `HexagonIsolationTest` (ArchUnit) garante que o hexágono só depende
de si mesmo e do Java (nada de Spring, JPA, outras bibliotecas, adaptadores
nem do `startup`), e que os adaptadores não dependem uns dos outros.

## Etapas da live

| Tag | Estágio | O que entra |
|---|---|---|
| `etapa-0` | Esqueleto | Projeto do Spring Initializr; classe principal no pacote `startup` |
| `etapa-1` | Design | As três portas como interfaces; regra ArchUnit |
| `etapa-2` | S1 + S2 | Teste JUnit como driver; hexágono com respostas fixas (S1), depois real com dublês (S2) |
| `etapa-3` | S3 | Controller REST; `HexagonConfig` monta o hexágono; profile `inmemory` |
| `etapa-4` | S4 + S5 | Adaptador JPA sobre PostgreSQL; troca por profile |
| `etapa-5` | Prova | Regra de independência entre adaptadores; este README |

Atrasou na live? `git checkout etapa-N` e siga dali.

### Demonstração da etapa 5

Anote qualquer classe do hexágono com `@Component` (ou importe um adaptador) e
rode `./mvnw test -Dtest=HexagonIsolationTest`: o teste falha e aponta a
violação. Desfaça a mudança e ele volta a passar.

## Exercício pós-live

Implemente o adaptador driven `adapter/fornotifyingemployees/email`, que
implementa `ForNotifyingEmployees` com Spring Mail (SMTP), ativado por
`@Profile`. Critérios: o hexágono não muda; o ArchUnit continua passando; os
testes do hexágono seguem com o mock.

## Referências

- Alistair Cockburn, [Hexagonal architecture: the original 2005 article](https://alistair.cockburn.us/hexagonal-architecture)
- Juan Manuel Garrido de Paz, [Ports and Adapters Pattern (Hexagonal Architecture)](https://jmgarridopaz.github.io/content/hexagonalarchitecture.html)
- Juan Manuel Garrido de Paz, [Hexagonal Architecture: An implementation guide](https://jmgarridopaz.github.io/content/hexagonalarchitecture-ig/intro.html)
- AWS Prescriptive Guidance, [Padrão de arquitetura hexagonal](https://docs.aws.amazon.com/pt_br/prescriptive-guidance/latest/cloud-design-patterns/hexagonal-architecture.html)

## Licença

[MIT](LICENSE).
