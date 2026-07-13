# Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : "has"
    USERS ||--o{ PASSWORD_RESET_TOKENS : "requests"
    USERS ||--o{ SUBMISSIONS : "makes"
    USERS ||--o{ CONTEST_PARTICIPANTS : "registers"
    USERS ||--o{ LEADERBOARD_ENTRIES : "ranked in"
    USERS ||--o{ USER_SOLVED_PROBLEMS : "solves"
    USERS ||--o{ CONTEST_PROBLEM_STATES : "progress"
    USERS ||--o{ PROBLEMS : "authors"

    PROBLEMS ||--o{ PROBLEM_TAGS : "tagged"
    TAGS ||--o{ PROBLEM_TAGS : "tags"
    PROBLEMS ||--o{ PROBLEM_SAMPLES : "shows"
    PROBLEMS ||--o{ TEST_CASES : "judged by"
    PROBLEMS ||--o{ SUBMISSIONS : "receives"
    PROBLEMS ||--o{ CONTEST_PROBLEMS : "included in"
    PROBLEMS ||--o{ USER_SOLVED_PROBLEMS : "solved"

    LANGUAGES ||--o{ SUBMISSIONS : "written in"

    CONTESTS ||--o{ CONTEST_PROBLEMS : "contains"
    CONTESTS ||--o{ CONTEST_PARTICIPANTS : "has"
    CONTESTS ||--o{ LEADERBOARD_ENTRIES : "ranks"
    CONTESTS ||--o{ SUBMISSIONS : "scopes"
    CONTESTS ||--o{ CONTEST_PROBLEM_STATES : "tracks"

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        varchar role
        int rating
        int max_rating
        boolean enabled
        timestamptz created_at
    }
    PROBLEMS {
        bigint id PK
        varchar slug UK
        varchar title
        text statement
        varchar difficulty
        int time_limit_ms
        int memory_limit_mb
        boolean published
        bigint author_id FK
    }
    TAGS {
        bigint id PK
        varchar name UK
        varchar slug UK
    }
    PROBLEM_TAGS {
        bigint problem_id PK,FK
        bigint tag_id PK,FK
    }
    TEST_CASES {
        bigint id PK
        bigint problem_id FK
        int ordering
        text input
        text expected_output
        int points
        boolean is_sample
    }
    PROBLEM_SAMPLES {
        bigint id PK
        bigint problem_id FK
        int ordering
        text input
        text output
    }
    LANGUAGES {
        bigint id PK
        varchar name UK
        varchar code UK
        varchar compile_cmd
        varchar run_cmd
        varchar source_file
    }
    SUBMISSIONS {
        bigint id PK
        bigint user_id FK
        bigint problem_id FK
        bigint contest_id FK
        bigint language_id FK
        text source_code
        varchar verdict
        int score
        int time_used_ms
        int memory_used_kb
        timestamptz created_at
    }
    CONTESTS {
        bigint id PK
        varchar slug UK
        varchar title
        timestamptz start_time
        timestamptz end_time
        int penalty_minutes
        boolean published
    }
    CONTEST_PROBLEMS {
        bigint id PK
        bigint contest_id FK
        bigint problem_id FK
        varchar label
        int points
    }
    CONTEST_PARTICIPANTS {
        bigint id PK
        bigint contest_id FK
        bigint user_id FK
    }
    CONTEST_PROBLEM_STATES {
        bigint id PK
        bigint contest_id FK
        bigint user_id FK
        bigint problem_id FK
        boolean solved
        int wrong_attempts
        int score
    }
    LEADERBOARD_ENTRIES {
        bigint id PK
        bigint contest_id FK
        bigint user_id FK
        int problems_solved
        int total_score
        int penalty_minutes
    }
    REFRESH_TOKENS {
        bigint id PK
        bigint user_id FK
        varchar token UK
        timestamptz expires_at
        boolean revoked
    }
    PASSWORD_RESET_TOKENS {
        bigint id PK
        bigint user_id FK
        varchar token UK
        timestamptz expires_at
        boolean used
    }
    USER_SOLVED_PROBLEMS {
        bigint user_id PK,FK
        bigint problem_id PK,FK
        timestamptz solved_at
    }
```
