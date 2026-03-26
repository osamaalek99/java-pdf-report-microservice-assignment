# Testing checklist

This project uses:
- Node’s built-in test runner for backend unit tests
- Spring Boot test (MockMvc) for the Java-service endpoint test

## Backend (Node)
```bash
cd backend
npm test
```

Manual API sanity (requires backend running and DB seeded):
```bash
curl -i 'http://localhost:5007/api/v1/auth/login' \
  -H 'Content-Type: application/json' \
  --data '{"username":"admin@school-admin.com","password":"3OU4zn3q6Zh9"}'
```

## Java-service
```bash
cd Java-service
./mvnw test
```

## End-to-end PDF download
Prereqs: backend on `:5007`, java-service on `:8081`, logged-in browser session.

- Frontend button: open `http://localhost:5173/app/students/<id>` → **Download PDF**
- Or via curl (after you have backend cookies + csrf token):
```bash
curl -L -o student-report.pdf \
  'http://localhost:5007/api/v1/students/<id>/report' \
  -H 'x-csrf-token: <csrf>' \
  -b 'accessToken=<...>; refreshToken=<...>; csrfToken=<csrf>'
```

## Optional: Java-service POST fast-path
Generates a PDF directly from a provided student JSON payload (no backend call).
```bash
curl -L -o student-report.pdf \
  'http://localhost:8081/api/v1/students/report' \
  -H 'content-type: application/json' \
  --data '{"id":123,"name":"Test Student","email":"test@example.com"}'
```
