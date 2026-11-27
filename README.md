# AluraFood

Sistema de pedidos de comida em arquitetura de microsserviços com Spring Boot e Spring Cloud. Projeto desenvolvido a partir dos cursos de microsserviços da Alura, com ajustes e evoluções próprias.

## Serviços

| Módulo | Porta | Responsabilidade |
|---|---|---|
| `server` | 8081 | Service discovery (Eureka Server) |
| `gateway` | 8082 | API Gateway com roteamento pelo Eureka |
| `pedidos` | aleatória | Cadastro de pedidos e atualização de status |
| `pagamentos` | aleatória | Cadastro e confirmação de pagamentos |

Os serviços de pedidos e pagamentos sobem em porta aleatória e se registram no Eureka, o que permite rodar várias instâncias com balanceamento de carga pelo gateway (`/pedidos-ms/**` e `/pagamentos-ms/**`).

## Comunicação entre serviços

- **Síncrona:** ao confirmar um pagamento, `pagamentos` chama `pedidos` via OpenFeign para marcar o pedido como pago. A chamada é protegida por circuit breaker (Resilience4j); se o serviço de pedidos estiver fora, o pagamento fica como `CONFIRMADO_SEM_INTEGRACAO`.
- **Assíncrona:** cada pagamento criado é publicado como JSON na exchange fanout `pagamentos.ex` do RabbitMQ. O serviço de pedidos consome a fila `pagamentos.detalhes-pedido`.

```
cliente ──> gateway ──> pedidos-ms ◄── Feign ── pagamentos-ms
               │                                    │
               └──────────── Eureka ────────────────┘
                                                    │
pedidos-ms ◄── pagamentos.detalhes-pedido ◄── pagamentos.ex (RabbitMQ)
```

## Stack

- Java 21, Spring Boot 3 e Spring Cloud (Eureka, Gateway, OpenFeign)
- Resilience4j (circuit breaker e fallback)
- RabbitMQ
- Spring Data JPA, MySQL e Flyway
- JUnit 5 e Mockito

## Como executar

```bash
docker compose up -d             # MySQL e RabbitMQ
mvn -pl server spring-boot:run
mvn -pl gateway spring-boot:run
mvn -pl pedidos spring-boot:run
mvn -pl pagamentos spring-boot:run
```

Os bancos `alurafood-pedidos` e `alurafood-pagamento` são criados automaticamente e as tabelas vêm das migrações do Flyway.

- Eureka: `http://localhost:8081`
- Exemplo pelo gateway: `GET http://localhost:8082/pedidos-ms/pedidos`
- RabbitMQ: `http://localhost:15672`

Testes:

```bash
mvn test
```
