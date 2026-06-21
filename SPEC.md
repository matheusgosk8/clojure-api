# API Spec

Stack: Clojure, Ring, Reitit, Muuntaja, Malli, next.jdbc, PostgreSQL.

## Architecture

Hexagonal. Four layers, strict inward dependency rule:

```
handlers → services → repositories → db
models (DTOs) shared across layers, no layer skipping
```

- `handlers/` — HTTP boundary. Parse req, validate DTO, call service, return res.
- `services/` — business logic, orchestration, no HTTP or DB concerns.
- `repositories/` — SQL only, returns plain maps.
- `models/` — Malli schemas for DTOs, input/output validation.
- `db.clj` — single datasource, env-configured.
- `routes.clj` — Reitit router, middleware chain, mounts handlers.
- `core.clj` — starts Jetty, nothing else.

## Structure

```
src/minha_api/
├── core.clj
├── routes.clj
├── db.clj
├── handlers/
├── services/
├── repositories/
└── models/
```

## Rules

- Handlers never touch DB.
- Services never import Ring or Reitit.
- Repositories return `as-unqualified-maps`, no domain logic.
- All external input validated with Malli before reaching service.
- Env vars via `environ`, never hardcoded.
- One namespace per entity per layer.

## Models

Malli schemas. Two per entity minimum: input DTO and response DTO.

```clojure
(def CreateEntityDTO [:map [:field type?]])
(def EntityResponseDTO [:map [:id int?] [:field type?]])
```

## Middleware chain (Reitit)

```
muuntaja/format-middleware
rrc/coerce-exceptions-middleware
rrc/coerce-request-middleware
rrc/coerce-response-middleware
```

## Agent guidance

- Infer entity name from context, generate all four files (handler, service, repository, model).
- Never add deps beyond the declared stack.
- Keep functions small, pure where possible.
- No framework magic — explicit is preferred.
