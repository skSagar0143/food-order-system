# Foodzie — Food Ordering Platform

This repository is the in-progress conversion of the original Foodzie multi-service application into a **Spring Boot modular monolith** with the existing React/Vite web client.

## Architecture target

- One Spring Boot application and one backend JAR.
- Feature packages: auth, users, restaurants/menu, cart, orders, payments, delivery/location, notifications, search and realtime.
- MySQL is the only application database. MongoDB and MongoDB CDC are not part of the target architecture.
- Kafka is used for asynchronous domain events. Modules call each other directly for in-process operations.
- Redis is used for short-lived live-driver location and cache data, not as an application database.
- React/Vite frontend is retained.

## Stack

- JDK 25
- Spring Boot 4.2.1
- Maven
- MySQL 8.4
- Kafka broker (connect the Kafka installation already running on your machine)
- Redis 7
- React 18 + Vite + TypeScript

## Run locally (Windows)

### 1. Start MySQL and Redis

From the repository root:

```cmd
cd backend
docker compose up -d mysql redis
```

If you already run MySQL and Redis locally, you can use those instead. The compose file does not start Kafka; set `KAFKA_BOOTSTRAP_SERVERS` to your existing Kafka broker (default `localhost:9092`).

### 2. Configure backend

Copy `backend/.env.example` values into your environment, or set the variables in your IDE run configuration:

- `DB_URL=jdbc:mysql://localhost:3306/food_order_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- `DB_USERNAME=root`
- `DB_PASSWORD=root` (change this if your local MySQL root password differs)
- `KAFKA_BOOTSTRAP_SERVERS=localhost:9092`
- `REDIS_HOST=localhost`
- `REDIS_PORT=6379`
- `JWT_SECRET` (use a random secret of at least 32 bytes)

To create the first admin account, set all three variables before the first backend start:
`BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_USERNAME`, and `BOOTSTRAP_ADMIN_PASSWORD` (minimum 12 characters). No default admin password is committed. After creating the account, remove the bootstrap variables.

### 3. Start backend

```cmd
cd backend
mvn clean verify
mvn spring-boot:run
```

The backend listens on `http://localhost:8080`. Health check: `http://localhost:8080/actuator/health`.

Flyway applies versioned SQL migrations. Hibernate uses `ddl-auto: validate`; it does not silently alter production tables.

### 4. Start frontend

Open a second terminal:

```cmd
cd frontend
npm ci
npm run dev
```

The Vite development server listens on port `3001` and proxies `/api` and OAuth paths to the monolith on port `8080`.

## Implemented in this migration branch

- Single Spring Boot 4.2 / Java 25 application.
- MySQL + JPA + Flyway baseline and relational schema migrations.
- Customer registration/login, HS256 JWT issuance, refresh-token rotation, logout.
- Public restaurant/menu reads; restaurant owner onboarding, menu CRUD and open/close status.
- Customer profile and address APIs.
- Cart CRUD with server-side menu pricing and single-restaurant validation.
- Order creation, order history/detail, restaurant order listing and status transitions.
- Razorpay payment initiation/webhook integration (credentials are optional until payment is configured).
- Redis-backed short-lived driver location, driver profile/status and admin KYC/role management.
- Driver delivery history and earnings summary APIs; completed-delivery events create idempotent history/payout records, and accepted offers increment active-delivery counts.
- MySQL-backed restaurant search by name/menu and distance.
- Kafka order lifecycle event publication and notification persistence.
- Existing React screens, styles, API clients, Vite setup and food-image assets.

## Remaining migration work

The remaining work includes MFA enrollment/verification, Google/GitHub OAuth callback handling, real email/SMS/push notification providers, multi-instance WebSocket/SSE fan-out, recommendation and analytics/bulk-import features, payment refund/reconciliation flows, and end-to-end tests. Driver earnings currently use a configurable delivery-fee share (`app.delivery.driver-payout-ratio`, default `0.80`); confirm the commercial payout policy before production. Restaurant and driver SSE streams, Redis-based nearby-driver offers, WebSocket tracking, Cloudinary uploads and reverse geocoding are present but still need real-account integration testing. The imported frontend is retained, but every UI flow must be tested against the monolith before the conversion can be called complete.
