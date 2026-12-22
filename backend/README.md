# Backend — Foodzie Modular Monolith

## Stack
- JDK 25, Spring Boot 4.2.1, Maven
- MySQL via Spring Data JPA (only application database)
- Kafka via Spring Kafka for asynchronous domain events
- Spring Security resource-server baseline; JWT issuer configuration must be supplied before enabling protected API flows.

## Run
1. Start MySQL and create `food_order_system`.
2. Copy `.env.example` values to your local environment and set `DB_PASSWORD`.
3. Ensure Kafka is reachable at `KAFKA_BOOTSTRAP_SERVERS`.
4. Run `mvn clean test`, then `mvn spring-boot:run`.

Schema migrations and the remaining feature modules are being added in subsequent migration commits. Hibernate schema mode is `validate`; do not switch to `update` in production.
