# Todo App API

Java 21 / Spring Boot 3 todo REST API. Priorities, due dates, search,
filters, overdue stats.

## Endpoints
- `POST /api/todos` `{"title":"Revise BE","priority":"HIGH","dueDate":"2026-12-20"}` -> 201
- `GET /api/todos?done=false&priority=HIGH&q=spring` (pending first, then earliest due)
- `GET /api/todos/{id}` - `PUT /api/todos/{id}` (partial: unset fields kept)
- `PATCH /api/todos/{id}/toggle` - flip done
- `DELETE /api/todos/{id}` - `GET /api/todos/stats` -> total/done/pending/overdue
- `GET /healthz`

## Run
```sh
mvn spring-boot:run   # http://localhost:8081
curl -X POST localhost:8081/api/todos -H 'Content-Type: application/json' \
     -d '{"title":"Revise BE","priority":"HIGH"}'
mvn test
```

## Status / honest limits
Showcase starter, not production: in-memory store (todos vanish on
restart), single user, no auth. Next steps: PostgreSQL + JPA, JWT
auth with per-user todos, reminders, CI.
