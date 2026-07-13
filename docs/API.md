# REST API Reference

Base URL: `/api`. All responses use the envelope:

```json
{ "success": true, "message": "OK", "data": { ... }, "timestamp": "2026-07-12T10:00:00Z" }
```

Errors use:

```json
{ "success": false, "status": 400, "error": "Bad Request", "message": "...",
  "path": "/api/...", "fieldErrors": [{ "field": "email", "message": "must be a valid email" }],
  "timestamp": "..." }
```

Authenticated endpoints require `Authorization: Bearer <accessToken>`.
Interactive docs: `/swagger-ui.html`.

## Authentication — `/api/auth`

| Method | Path | Auth | Body | Description |
|--------|------|------|------|-------------|
| POST | `/signup` | public | `{username,email,password,fullName?}` | Register; returns token pair. `201` |
| POST | `/login` | public | `{usernameOrEmail,password}` | Authenticate; returns token pair |
| POST | `/refresh` | public | `{refreshToken}` | Rotate token pair |
| POST | `/logout` | public | `{refreshToken}` | Revoke a refresh token |
| POST | `/forgot-password` | public | `{email}` | Issue a reset token |
| POST | `/reset-password` | public | `{token,newPassword}` | Set new password |

## Users — `/api/users`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/me` | user | Own profile (rank, solved count) |
| PUT | `/me` | user | Update profile (`fullName,bio,country,avatarUrl`) |
| POST | `/me/change-password` | user | `{currentPassword,newPassword}` |
| GET | `/me/stats` | user | Aggregate statistics |
| GET | `/{username}` | public | Public profile |

## Problems — `/api/problems`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | public | List/search. Query: `search, difficulty, tag, page, size, sortBy, direction` |
| GET | `/{slug}` | public | Problem detail (unpublished visible to admins) |
| GET | `/tags/all` | public | All tags |

## Admin — Problems — `/api/admin/problems` (ADMIN)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/` | Create problem |
| PUT | `/{id}` | Update problem |
| DELETE | `/{id}` | Delete problem |
| GET | `/{id}/test-cases` | List test cases |
| POST | `/{id}/test-cases` | Add a test case |
| DELETE | `/{id}/test-cases/{testCaseId}` | Delete a test case |
| POST | `/{id}/test-cases/upload` | Bulk upload (`multipart/form-data`, `file`, `replaceExisting`) |

**Bulk upload format:** cases separated by a line `---`; within a case, input and
expected output are separated by a line `===`.

## Languages — `/api/languages`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | public | Enabled languages |

## Submissions — `/api/submissions`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/` | user | Submit `{problemId,languageId,contestId?,sourceCode}`. `202 Accepted` |
| GET | `/{id}/status` | public | Poll verdict/status |
| GET | `/{id}` | owner/admin | Full detail incl. source code |
| GET | `/me` | user | Own submissions (`problemId?, page, size`) |
| GET | `/problem/{problemId}` | public | Submissions for a problem |

## Contests — `/api/contests`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | public | List published contests |
| GET | `/{slug}` | public | Contest detail (problems hidden until start) |
| POST | `/{id}/register` | user | Register for a contest |

## Admin — Contests — `/api/admin/contests` (ADMIN)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/` | Create contest |
| PUT | `/{id}` | Update contest |
| DELETE | `/{id}` | Delete contest |
| POST | `/{id}/problems` | Add problem `{problemId,label,points,ordering?}` |
| DELETE | `/{id}/problems/{problemId}` | Remove problem |

## Leaderboard — `/api/leaderboard`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/contest/{contestId}` | public | Contest standings (`page, size`) |

## Dashboard — `/api/dashboard`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/` | user | Solved count, activity graph, accuracy, rating, recent activity |

## Admin — Users & Analytics — `/api/admin` (ADMIN)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/users` | List/search users (`search, page, size`) |
| PUT | `/users/{id}/role` | Change role `{role}` |
| PATCH | `/users/{id}/enabled?enabled=` | Enable/disable |
| DELETE | `/users/{id}` | Delete a non-admin user |
| GET | `/analytics` | Platform-wide statistics |

## Verdicts

`PENDING`, `JUDGING`, `ACCEPTED`, `WRONG_ANSWER`, `COMPILATION_ERROR`, `RUNTIME_ERROR`,
`TIME_LIMIT_EXCEEDED`, `MEMORY_LIMIT_EXCEEDED`, `OUTPUT_LIMIT_EXCEEDED`, `INTERNAL_ERROR`.

## Status Codes

`200 OK`, `201 Created`, `202 Accepted` (submission queued), `400` validation,
`401` unauthenticated, `403` forbidden, `404` not found, `409` conflict, `500` server error.
