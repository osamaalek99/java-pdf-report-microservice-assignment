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
- `BACKEND_USERNAME` (default `admin@school-admin.com`)
- `BACKEND_PASSWORD` (default `3OU4zn3q6Zh9`)
- `REPORT_SERVICE_TOKEN` (optional; if set, requests must include `X-Report-Service-Token`)

## API
- `GET /api/v1/students/{id}/report` → downloads a PDF report for the student.
