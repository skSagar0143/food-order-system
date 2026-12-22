# Foodzie Backend — Modular Monolith

## Runtime
- JDK 25 and Maven
- Spring Boot 4.2.1
- MySQL 8.4 with Spring Data JPA and Flyway (the only application database)
- Kafka for asynchronous domain events
- Redis for short-lived driver location and cache data
- Spring Security with HS256 JWT access tokens

## Run locally (Windows CMD)
From the repository root, start MySQL and Redis if they are not already running:

```cmd
cd backend
docker compose up -d mysql redis
```

Set the environment variables in the same terminal (use your own secure JWT secret):

```cmd
set DB_URL=jdbc:mysql://localhost:3306/food_order_system?createDatabaseIfNotExist=true^&useSSL=false^&allowPublicKeyRetrieval=true^&serverTimezone=UTC
set DB_USERNAME=root
set DB_PASSWORD=root
set JWT_SECRET=replace-this-with-a-random-secret-of-at-least-32-bytes
set KAFKA_BOOTSTRAP_SERVERS=localhost:9092
set REDIS_HOST=localhost
set REDIS_PORT=6379
```

If your local Kafka broker uses another listener, set `KAFKA_BOOTSTRAP_SERVERS` to that address. The Compose file intentionally does not install or replace Kafka.

For first-time admin provisioning, set `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_USERNAME`, and `BOOTSTRAP_ADMIN_PASSWORD` before the first start. Use a strong password (at least 12 characters); remove these variables after the account is created.

Run:

```cmd
mvn clean verify
mvn spring-boot:run
```

The API listens on `http://localhost:8080`; health is available at `/actuator/health`. Flyway applies SQL migrations and Hibernate validates the schema. Do not change production schema mode to `update`.

## Frontend
In a separate terminal from the repository root:

```cmd
cd frontend
npm ci
npm run dev
```

The Vite dev server uses port 3001 and proxies API requests to the backend.

## Security and configuration
Never commit JWT secrets, payment credentials, SMTP passwords, or Cloudinary keys. Configure optional integrations using environment variables. Do not expose the bootstrap admin password after initial provisioning.

## Migration status
The project is a working migration in progress, not yet a feature-complete replacement for every original microservice. The root README tracks remaining feature parity and integration testing.