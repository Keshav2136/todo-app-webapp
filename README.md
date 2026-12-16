# Todo App (Web + API)

Java 21 / Spring Boot 3 todo REST API. Priorities, due dates, search,
filters, overdue stats.

## Web UI
Thymeleaf dashboard at `GET /`: stats cards (total/pending/done/overdue),
add-todo form, search/status/priority filters, toggle and delete buttons.
It uses the same `TodoService` as the REST API, so web and API
see the same todos. Run `mvn spring-boot:run`, then open
http://localhost:8081/ in a browser. Like the API, the web UI has no auth by default; data lives in
in-memory H2 unless the Postgres profile is on (see below).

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
Showcase starter, not production: single user, no per-user auth
(optional API key only, see below), schema managed by Hibernate
`ddl-auto=update` instead of migrations. Default H2 data vanishes on
restart; use the Postgres profile for persistence. Next steps: JWT
auth with per-user todos, Flyway migrations, reminders, CI.

## PostgreSQL / Supabase (optional)

Default run and `mvn test` need no database server: JPA uses in-memory
H2 (`jdbc:h2:mem:todo_app`), so todos vanish on restart. For persistence,
activate the `postgres` profile (`application-postgres.properties`),
which reads `SPRING_DATASOURCE_URL` / `SPRING_DATASOURCE_USERNAME` /
`SPRING_DATASOURCE_PASSWORD` from the environment. Schema is created/
updated by Hibernate (`JPA_DDL_AUTO=update` by default); use Flyway or
Liquibase migrations before calling this production.

Local Postgres via Docker:

```sh
docker compose up -d postgres          # postgres:16 on localhost:15432
SPRING_PROFILES_ACTIVE=postgres \
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:15432/todo_app \
SPRING_DATASOURCE_USERNAME=app SPRING_DATASOURCE_PASSWORD=app \
  mvn spring-boot:run                  # http://localhost:8081
```

(`app`/`app` are throwaway local-dev credentials from
`docker-compose.yml`, overridable via `POSTGRES_USER`/`POSTGRES_PASSWORD`;
see `.env.example`. Spring Boot does not load `.env` files by itself,
so export the variables or set them on your host.)

Supabase is just hosted PostgreSQL, so the same profile works; only
the connection string changes. Supabase dashboards hand out a
`DATABASE_URL` like
`postgresql://postgres.<project-ref>:<password>@aws-0-<region>.pooler.supabase.com:6543/postgres`.
This app does not parse `DATABASE_URL` directly: convert it to JDBC by
moving credentials into the username/password variables:

```sh
SPRING_PROFILES_ACTIVE=postgres \
SPRING_DATASOURCE_URL='jdbc:postgresql://aws-0-<region>.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0' \
SPRING_DATASOURCE_USERNAME='postgres.<project-ref>' \
SPRING_DATASOURCE_PASSWORD='<database password from the Supabase dashboard>' \
  mvn spring-boot:run
```

Pooler notes: port 6543 is PgBouncer in transaction mode, hence
`prepareThreshold=0` (server-side prepared statements do not survive
transaction pooling) and `sslmode=require`. For the first run / schema
changes, the session pooler or direct connection
(`db.<project-ref>.supabase.co:5432`, username `postgres`) is the
safer choice; direct connections may require IPv6 or Supabase's IPv4
add-on depending on plan. A direct database connection is a trusted
backend credential and bypasses Supabase Row Level Security, so keep
it server-side only, never in a frontend or in git, and rotate it if
it ever leaks.

## Optional API-key auth / JWT

Auth is off by default. Set `API_KEY` in the environment and every
`/api/**` request must then send header `X-API-Key: <value>`
(constant-time comparison in `ApiKeyAuthFilter`; missing/wrong key
gets `401`). Unset/blank `API_KEY` disables the check, which is how
local runs and tests work with no secret in the repo. Scope is honest:
`/healthz`, the Thymeleaf dashboard and any public redirect routes are
not covered (a browser cannot attach the header), so do not expose
the dashboard publicly without real auth in front of it.

JWT is not implemented here; an API key identifies a caller, not a
user. To add user auth, add
`spring-boot-starter-oauth2-resource-server`, set
`spring.security.oauth2.resourceserver.jwt.issuer-uri` from the
environment (for Supabase Auth:
`https://<project-ref>.supabase.co/auth/v1`, which publishes JWKS for
signature validation), require a valid `Authorization: Bearer <jwt>`
on `/api/**`, and authorize on its claims (`sub`, `aud`, `exp`, role).
Never validate tokens with the Supabase `service_role` key in app
code, and never ship that key to a client.
