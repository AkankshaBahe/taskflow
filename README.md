# TaskFlow

A small task tracker: projects, a three-column board, and per-user sign-in.

**Live demo:** https://akankshabahe.github.io/taskflow/
**API:** https://taskflow-m8io.onrender.com

**First load:** free hosting sleeps after a quiet spell, so the first visit can take up to a minute. After that it is quick.

**Demo account:** `demo@taskflow.dev` / `demo1234`

![The board](docs/images/board.png)

## What it does

- Register or sign in; the API returns a JWT and the web app keeps it in `localStorage`.
- Create projects. Each project belongs to one user, and every query is scoped to the signed-in user.
- Add tasks with a priority and an optional due date, and move them across To do → In progress → Done.
- Delete tasks, or delete a project (its tasks go with it).
- Every project shows how many of its tasks are still open.

## Stack

| Layer | Choice | Why |
| --- | --- | --- |
| API | Spring Boot 3.3, Java 21 | The stack I work in day to day: Spring MVC, Spring Data JPA, Spring Security. |
| Auth | JWT (HS256, `jjwt`) | Stateless: no server session to store, so the API scales horizontally without sticky sessions. |
| Database | H2 in memory, behind JPA | Zero setup for a demo. Swapping in PostgreSQL is a URL and a driver, because nothing in the code depends on H2. |
| Web | React 18 + TypeScript + Vite | Fast dev loop, and TypeScript keeps the API contract honest on the client side. |
| Tests | JUnit 5 + MockMvc | Tests drive the real HTTP layer, security filters included. |

## API

| Method | Path | What it does |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Create an account, returns a token |
| `POST` | `/api/auth/login` | Sign in, returns a token |
| `GET` | `/api/me` | The signed-in user |
| `GET` | `/api/health` | Liveness check used by the host |
| `GET` | `/api/projects` | My projects, newest first, with open/done counts |
| `POST` | `/api/projects` | Create a project |
| `GET` `PUT` `DELETE` | `/api/projects/{id}` | Read, rename, delete |
| `GET` | `/api/projects/{id}/tasks?status=TODO` | Tasks in a project, optionally filtered |
| `POST` | `/api/projects/{id}/tasks` | Add a task |
| `GET` `PATCH` `DELETE` | `/api/tasks/{id}` | Read, update (status, title, priority, due date), delete |

Errors come back as RFC 9457 problem details, and validation failures list every bad field at once:

```json
{ "status": 400, "detail": "Some fields are invalid", "fields": { "title": "must not be blank" } }
```

## Design decisions worth knowing

**Another user's project answers 404, not 403.** Every lookup includes the owner id
(`findByIdAndOwnerId`), so a project that is not yours is indistinguishable from one that
does not exist. That way the API never confirms that someone else's project id is real.

**Controllers speak in records, not entities.** `ProjectResponse` and `TaskResponse` are what the
API returns, so a JPA entity change cannot silently change the public shape of the API, and a
lazy relationship can never be serialised by accident.

**`TaskUpdateRequest` is a separate record from `TaskRequest`.** On a PATCH a `null` field means
"leave it alone", so the two payloads cannot share one type without turning "clear the due date"
into "don't touch the due date".

**Stateless security.** `JwtAuthenticationFilter` reads the bearer token, loads the user, and puts
them in the security context. The filter chain has no session and CSRF is off because there is no
cookie to forge. CORS is an explicit origin list, since the browser sends an `Authorization` header.

**Passwords are BCrypt hashes, and the check is the same for "no such user" and "wrong password"**
so the login endpoint does not reveal which emails have accounts.

## Running it

```bash
# API (Java 21, Maven)
cd backend
mvn spring-boot:run          # http://localhost:8080

# Web (Node 20+)
cd frontend
npm install
npm run dev                  # http://localhost:5173, talks to localhost:8080
```

Configuration is environment driven: `JWT_SECRET` (32+ bytes), `CORS_ORIGINS`, `SEED_DEMO_DATA`,
`DB_URL` / `DB_USER` / `DB_PASSWORD`, `PORT`.

## Tests

```bash
cd backend && mvn test       # 11 tests
```

The suite covers the auth flow (register, duplicate email, weak password, login success and
failure, missing and invalid tokens) and the project/task flow (create, move across the board,
filter by status, delete a project with its tasks, and the case that matters most: user B cannot
read or write user A's project).

The web app is checked by hand in a browser at the sizes in the screenshots, and by `npm run build`,
which type-checks it.

## Deployment

- API: Docker image (`backend/Dockerfile`) on a free Render web service; `render.yaml` describes it.
- Web: GitHub Pages, built and published by `.github/workflows/pages.yml`, with `VITE_API_BASE` set
  to the API URL in repository variables.
- CI: `.github/workflows/ci.yml` runs the backend tests and the frontend build on every push.

## What I would add next

- PostgreSQL plus Flyway migrations instead of the in-memory database.
- Refresh tokens and a short access-token lifetime; right now a token simply expires after 12 hours.
- Drag and drop on the board, with the same optimistic update the arrow buttons use.
- Pagination on the task list, which is fine at demo size but not at a few thousand tasks.
