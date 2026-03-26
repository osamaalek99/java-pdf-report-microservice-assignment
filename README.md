# Assignment workspace

This repository contains the completed solution for the skill test:
- Finished missing student CRUD handlers in the Node.js backend.
- Added a standalone Java microservice that generates student PDF reports by consuming the backend API.
- Wired a “Download PDF” action into the frontend (through a Node proxy endpoint).

## Services
- `frontend/`: React app
- `backend/`: Node/Express API
- `Java-service/`: Java PDF report service (called by backend)
- `seed_db/`: schema + seed data

## Run (local)
1) Seed DB (see `seed_db/README.md`)
2) Start backend
```bash
cd backend
npm install
cp .env.example .env
npm start
```
3) Start frontend
```bash
cd frontend
npm install
npm run dev
```
4) Start Java-service
```bash
cd Java-service
./mvnw spring-boot:run
```

## Report download
- Backend endpoint (proxies to Java-service): `GET /api/v1/students/:id/report`
- UI: open a student profile and click **Download PDF**.
- Optional Java-service endpoint: `POST http://localhost:8081/api/v1/students/report` (generate PDF from provided student JSON; not used by Node).

## What was implemented
- Backend: completed student endpoints (`GET/POST/PUT/DELETE /api/v1/students`, `POST /api/v1/students/:id/status`).
- Java-service: `GET /api/v1/students/{id}/report` generates a PDF with PDFBox using data fetched from Node.
- Backend proxy: `GET /api/v1/students/:id/report` streams the PDF from Java-service to the browser.
- Security: Node ↔ Java-service protected via optional `REPORT_SERVICE_TOKEN`.
- Tests: backend proxy unit test + Java controller test.

## Tests
See `TESTING.md`.
