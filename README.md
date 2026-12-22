# Foodzie — Food Ordering Platform

This repository is the in-progress conversion of the original Foodzie multi-service application into a **Spring Boot modular monolith** with the existing React/Vite web client.

## Architecture

- One Spring Boot application and one backend JAR.
- Feature modules: auth, users, restaurants/menu, cart, orders, payments, delivery/location, notifications, search, recommendations and realtime.
- MySQL is the only application database; MongoDB and MongoDB CDC are excluded.
- Kafka handles asynchronous domain events; modules call each other directly for in-process operations.
- Redis stores short-lived driver locations and cache data.
- React/Vite/TypeScript frontend is retained.

## Stack

JDK 25, Spring Boot 4.2.1, Maven, MySQL 8.4, Kafka, Redis 7, React 18, Vite and TypeScript.

## Run locally (Windows)

Start MySQL and Redis from the repository root:

```cmd
cd backend
docker compose up -d mysql redis
```

Kafka is not started by this Compose file. Use your existing broker at `localhost:9092`, or set `KAFKA_BOOTSTRAP_SERVERS`.

Set backend environment variables (copy values from `backend/.env.example`):

- `DB_URL=jdbc:mysql://localhost:3306/food_order_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- `DB_USERNAME=root`, `DB_PASSWORD=root` (change if your local password differs)
- `JWT_SECRET` is optional for local development (a development-only fallback is provided); set a random value of at least 32 bytes for deployments
- `KAFKA_BOOTSTRAP_SERVERS=localhost:9092`
- `REDIS_HOST=localhost`, `REDIS_PORT=6379`

For first admin provisioning, set `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_USERNAME`, and `BOOTSTRAP_ADMIN_PASSWORD` before the first start. Use a strong password (minimum 12 characters) and remove the bootstrap variables after account creation.

Run backend:

```cmd
cd backend
mvn clean verify
mvn spring-boot:run
```

Health endpoint: `http://localhost:8080/actuator/health`. Flyway applies versioned SQL migrations and Hibernate validates the schema.

Run frontend in another terminal:

```cmd
cd frontend
npm ci
npm run dev
```

Vite listens on port 3001 and proxies API calls to port 8080.

## Implemented in the monolith

- Customer registration/login, JWT access tokens, refresh rotation, logout, authenticator-app TOTP MFA and Google/GitHub OAuth using one-time code exchange.
- Restaurant onboarding, public menu, owner CRUD, CSV menu import/export and MySQL search.
- Customer profile/addresses, cart and order workflows.
- Razorpay payment initiation/webhook plus admin refund and refund-reconciliation APIs.
- Redis driver location, driver offers/status, WebSocket tracking, driver history and earnings.
- Kafka order lifecycle events, in-app notification persistence, SMTP email, optional Twilio SMS and Firebase Cloud Messaging push delivery (browser opt-in and device-token registration).
- MySQL order-history-based restaurant recommendations.
- Restaurant menu CSV import/export with row validation and all-or-nothing imports; super-admin CSV bulk user and restaurant provisioning.
- Admin analytics, authentication audit logs and bootstrap admin provisioning.
- React/Vite client, API clients and existing UI screens.

## Remaining development / integration work

- Supply deployment credentials and provider configuration: Google/GitHub OAuth client IDs, Firebase Admin service-account JSON plus web/VAPID settings, Razorpay keys/webhook secret, SMTP, Twilio, Cloudinary and maps.
- Native mobile clients (if shipped separately) must obtain their own FCM device tokens and register them through the authenticated push-subscription API; the React web client already includes browser token registration.
- Complete real-provider sandbox and end-to-end acceptance checks after credentials are configured.
- Confirm operational policies such as driver payout ratio, refund policy, notification consent and retention before production.

## Testing and release readiness

Automated CI is not a substitute for manual acceptance and end-to-end testing. Before release, verify all roles and flows against a real MySQL/Kafka/Redis environment, payment gateway sandbox, notification providers, and multi-instance deployment. This repository should not be described as production-ready until those checks pass.
