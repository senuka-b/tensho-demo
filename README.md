# Dealership

Prototype web application for a vehicle dealership operating in Germany, selling
**electric cars** and **cargo bikes** — built so the inventory can change or expand
over time without code changes.

## Stack

- **Backend** — Spring Boot 3 (Java 21), Spring Modulith, PostgreSQL, Flyway
- **Frontend** — Next.js (App Router, TypeScript), Tailwind CSS, shadcn/ui
- **Delivery** — Docker Compose

## Quickstart

```bash
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api/v1
- API docs: http://localhost:8080/swagger-ui.html

Detailed architecture documentation lives in [`docs/`](docs/).
