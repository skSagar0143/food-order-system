# Foodzie Backend — Modular Monolith

## Runtime
- JDK 25 and Maven
- Spring Boot 4.2.1
- MySQL 8.4 with Spring Data JPA and Flyway (only application database)
- Kafka for asynchronous domain events
- Redis for short-lived driver location and cache
- Spring Security with HS256 JWT access tokens and TOTP MFA

## Run locally (Windows CMD)
From repository root, start MySQL and Redis if needed:

```cmd
cd backend
docker compose up -d mysql redis
```

Set the database, Redis, and Kafka environment variables. For local development, the application supplies a clearly marked fallback JWT secret; override it with a random secret of at least 32 bytes when desired:

```cmd
set DB_URL=jdbc:mysql://localhost:3306/food_order_system?createDatabaseIfNotExist=true^&useSSL=false^&allowPublicKeyRetrieval=true^&serverTimezone=UTC
set DB_USERNAME=root
set DB_PASSWORD=root
set KAFKA_BOOTSTRAP_SERVERS=localhost:9092
set REDIS_HOST=localhost
set REDIS_PORT=6379
```

Optional integrations:
- Google OAuth: `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`; register `http://localhost:8080/login/oauth2/code/google` as the authorized redirect URI.
- GitHub OAuth: `GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET`; set callback URL to `http://localhost:8080/login/oauth2/code/github` and grant `read:user` plus `user:email`.
- SMTP: `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`
- Twilio SMS: `TWILIO_ACCOUNT_SID`, `TWILIO_AUTH_TOKEN`, `TWILIO_FROM_NUMBER`; user phone numbers must be E.164 format.
- Firebase push: `FIREBASE_CREDENTIALS_PATH` (path to Firebase service-account JSON), `FIREBASE_PROJECT_ID`, and browser config values `FIREBASE_WEB_API_KEY`, `FIREBASE_WEB_AUTH_DOMAIN`, `FIREBASE_WEB_PROJECT_ID`, `FIREBASE_WEB_APP_ID`, `FIREBASE_VAPID_KEY`. Browser push can be enabled from Profile → Account Security. Mobile clients register tokens with authenticated `POST /api/v1/push-subscriptions`; do not commit the service-account JSON.
- Razorpay: `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET`
- Cloudinary: `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`

For first-time admin provisioning, set `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_USERNAME`, and `BOOTSTRAP_ADMIN_PASSWORD` (at least 12 characters) before first start. Remove them after provisioning.

Run:

```cmd
mvn clean verify
mvn spring-boot:run
```

Health: `http://localhost:8080/actuator/health`. Flyway applies SQL migrations; Hibernate validates the schema. Do not use `ddl-auto=update` in production.

## Frontend

```cmd
cd frontend
npm ci
npm run dev
```

## Realtime scaling

WebSocket tracking and restaurant/driver SSE notifications are fanned out through the Redis Pub/Sub channel `foodzie:realtime:v1`. All application instances must share the same Redis deployment and network access to that channel.

## Security
Never commit JWT secrets, gateway credentials, SMTP/Twilio passwords, or Cloudinary keys. Keep webhook secrets private. Use sandbox credentials for integration tests.
