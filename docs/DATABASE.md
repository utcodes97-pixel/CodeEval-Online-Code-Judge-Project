# Database Schema

PostgreSQL, managed by **Flyway** migrations in
`backend/src/main/resources/db/migration` (`V1__init_schema.sql`, `V2__seed_data.sql`).
The schema is normalized to 3NF with foreign keys, check constraints and indexes.

## Tables

### `users`
Core account table. `role` is checked to `USER|ADMIN`. `rating`/`max_rating` default 1500.
Unique constraints on `username` and `email`. Indexed on `rating DESC` for ranking.

### `refresh_tokens`
One row per issued refresh token, with `expires_at` and `revoked`. Enables rotation and
family revocation on reuse. FK → `users` (cascade delete). Hourly cleanup job purges expired rows.

### `password_reset_tokens`
Single-use, time-limited tokens for the password reset flow.

### `tags` / `problem_tags`
`tags` holds the tag vocabulary (`name`, `slug`). `problem_tags` is the many-to-many join
between problems and tags (composite PK, indexed on `tag_id` for reverse lookups).

### `problems`
The problem bank. Holds statement, formats, constraints, explanation, `difficulty`
(`EASY|MEDIUM|HARD`), `time_limit_ms`, `memory_limit_mb`, denormalized
`total_submissions`/`accepted_submissions` counters, and `published`. Unique `slug`.
Indexed on `difficulty`, `published`, and `lower(title)` for search.

### `problem_samples`
Visible example I/O shown on the problem page (ordered).

### `test_cases`
Hidden test cases used for judging (`input`, `expected_output`, `points`, `is_sample`,
`ordering`). FK → `problems` (cascade). Indexed on `problem_id`.

### `languages`
Supported languages with `compile_cmd`, `run_cmd`, `source_file`, and `time_factor` /
`memory_factor` multipliers applied to each problem's base limits (e.g. Java gets 2× time).

### `submissions`
Every submission with `verdict` (checked enum), `score`, `time_used_ms`, `memory_used_kb`,
`passed_tests`/`total_tests`, `failed_test_index`, `compile_output`, `error_message`.
FKs to `users`, `problems`, optional `contest`, `languages`. Indexed on
`(user_id, created_at DESC)`, `problem_id`, `contest_id`, and `verdict`.

### `contests` / `contest_problems` / `contest_participants`
Contest definition (with `start_time < end_time` check and `penalty_minutes`), the
problems included (unique `(contest_id, problem_id)` and `(contest_id, label)`), and the
registered participants (unique `(contest_id, user_id)`).

### `contest_problem_states`
Per-participant, per-problem judging state (`solved`, `wrong_attempts`, `solved_at`,
`score`) — the source of truth for leaderboard recomputation.

### `leaderboard_entries`
Denormalized per-contest standing (`problems_solved`, `total_score`, `penalty_minutes`,
`last_accepted_at`) with a composite ranking index
`(contest_id, total_score DESC, penalty_minutes ASC)` for fast leaderboard reads.

### `user_solved_problems`
Fast lookup of which problems a user has solved (composite PK `(user_id, problem_id)`).

## Key Constraints & Indexes (summary)

- **Uniqueness:** `users.username`, `users.email`, `problems.slug`, `contests.slug`,
  `tags.name`, `tags.slug`, `languages.code`, `refresh_tokens.token`.
- **Check constraints:** role, difficulty, verdict enums; positive time/memory limits;
  `contests.end_time > contests.start_time`.
- **Cascades:** deleting a problem removes its tags-join, samples, and test cases;
  deleting a user removes their tokens, submissions and contest data.
- **Performance indexes:** ranking (`users.rating`), search (`lower(problems.title)`),
  submission history, and leaderboard ordering.

See [`ER_DIAGRAM.md`](ER_DIAGRAM.md) for the visual model.
