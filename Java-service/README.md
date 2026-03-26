# Java-service (PDF report microservice)

## Requirements
- Java 17
- Maven
- Node backend + Postgres running (this service does **not** connect to DB directly)

## Run
```bash
cd Java-service
./mvnw spring-boot:run
```

## Config (env vars)
- `SERVER_PORT` (default `8081`)
- `BACKEND_BASE_URL` (default `http://localhost:5007/api/v1`)
- `REPORT_SERVICE_TOKEN` (optional; if set, requests must include `X-Report-Service-Token`)

## API
- `GET /api/v1/students/{id}/report` → downloads a PDF report for the student.
- `POST /api/v1/students/report` → generates a PDF from a provided student JSON payload (optional fast-path).

### Auth headers
This service expects the caller (typically the Node backend) to forward backend auth:
- `Cookie` (must include `accessToken`, `refreshToken`, `csrfToken`)
- `X-CSRF-Token` (must match the `csrfToken` cookie)

For `POST /api/v1/students/report`, backend auth headers are not required (no backend call). If `REPORT_SERVICE_TOKEN` is set, include `X-Report-Service-Token`.
