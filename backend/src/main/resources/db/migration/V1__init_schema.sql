-- ===========================================================================
-- V1: Core schema for the Online Judge
-- Normalized (3NF) with FK constraints, checks and indexes.
-- ===========================================================================

-- ---------- LANGUAGES ----------
CREATE TABLE languages (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(50)  NOT NULL UNIQUE,          -- e.g. "C++17"
    code          VARCHAR(30)  NOT NULL UNIQUE,          -- e.g. "cpp", "java", "python"
    compile_cmd   VARCHAR(500),                          -- null for interpreted langs
    run_cmd       VARCHAR(500) NOT NULL,
    source_file   VARCHAR(100) NOT NULL,                 -- e.g. "Main.cpp"
    time_factor   NUMERIC(4,2) NOT NULL DEFAULT 1.0,     -- multiplier vs base time limit
    memory_factor NUMERIC(4,2) NOT NULL DEFAULT 1.0,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------- USERS ----------
CREATE TABLE users (
    id                BIGSERIAL PRIMARY KEY,
    username          VARCHAR(50)  NOT NULL UNIQUE,
    email             VARCHAR(255) NOT NULL UNIQUE,
    password_hash     VARCHAR(255) NOT NULL,
    role              VARCHAR(20)  NOT NULL DEFAULT 'USER'
                       CHECK (role IN ('USER','ADMIN')),
    full_name         VARCHAR(120),
    bio               VARCHAR(500),
    country           VARCHAR(80),
    avatar_url        VARCHAR(500),
    rating            INTEGER      NOT NULL DEFAULT 1500,
    max_rating        INTEGER      NOT NULL DEFAULT 1500,
    enabled           BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verified    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_users_rating ON users (rating DESC);

-- ---------- REFRESH TOKENS ----------
CREATE TABLE refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token       VARCHAR(500) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked     BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens (user_id);

-- ---------- PASSWORD RESET TOKENS ----------
CREATE TABLE password_reset_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token       VARCHAR(255) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    used        BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_pwd_reset_user ON password_reset_tokens (user_id);

-- ---------- TAGS ----------
CREATE TABLE tags (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(60) NOT NULL UNIQUE,
    slug  VARCHAR(60) NOT NULL UNIQUE
);

-- ---------- PROBLEMS ----------
CREATE TABLE problems (
    id                BIGSERIAL PRIMARY KEY,
    slug              VARCHAR(160) NOT NULL UNIQUE,
    title             VARCHAR(160) NOT NULL,
    statement         TEXT         NOT NULL,
    input_format      TEXT,
    output_format     TEXT,
    constraints       TEXT,
    explanation       TEXT,
    difficulty        VARCHAR(10)  NOT NULL
                       CHECK (difficulty IN ('EASY','MEDIUM','HARD')),
    time_limit_ms     INTEGER      NOT NULL DEFAULT 2000 CHECK (time_limit_ms > 0),
    memory_limit_mb   INTEGER      NOT NULL DEFAULT 256  CHECK (memory_limit_mb > 0),
    total_submissions INTEGER      NOT NULL DEFAULT 0,
    accepted_submissions INTEGER   NOT NULL DEFAULT 0,
    published         BOOLEAN      NOT NULL DEFAULT FALSE,
    author_id         BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_problems_difficulty ON problems (difficulty);
CREATE INDEX idx_problems_published ON problems (published);
CREATE INDEX idx_problems_title_trgm ON problems (lower(title));

-- ---------- PROBLEM <-> TAG (join) ----------
CREATE TABLE problem_tags (
    problem_id BIGINT NOT NULL REFERENCES problems(id) ON DELETE CASCADE,
    tag_id     BIGINT NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (problem_id, tag_id)
);
CREATE INDEX idx_problem_tags_tag ON problem_tags (tag_id);

-- ---------- SAMPLES (visible I/O shown on problem page) ----------
CREATE TABLE problem_samples (
    id           BIGSERIAL PRIMARY KEY,
    problem_id   BIGINT NOT NULL REFERENCES problems(id) ON DELETE CASCADE,
    ordering     INTEGER NOT NULL DEFAULT 0,
    input        TEXT   NOT NULL,
    output       TEXT   NOT NULL,
    explanation  TEXT
);
CREATE INDEX idx_samples_problem ON problem_samples (problem_id);

-- ---------- TEST CASES (hidden, used for judging) ----------
CREATE TABLE test_cases (
    id           BIGSERIAL PRIMARY KEY,
    problem_id   BIGINT  NOT NULL REFERENCES problems(id) ON DELETE CASCADE,
    ordering     INTEGER NOT NULL DEFAULT 0,
    input        TEXT    NOT NULL,
    expected_output TEXT NOT NULL,
    points       INTEGER NOT NULL DEFAULT 0,   -- for partial scoring; 0 => all-or-nothing
    is_sample    BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_testcases_problem ON test_cases (problem_id);

-- ---------- CONTESTS ----------
CREATE TABLE contests (
    id           BIGSERIAL PRIMARY KEY,
    slug         VARCHAR(160) NOT NULL UNIQUE,
    title        VARCHAR(160) NOT NULL,
    description  TEXT,
    start_time   TIMESTAMPTZ  NOT NULL,
    end_time     TIMESTAMPTZ  NOT NULL,
    penalty_minutes INTEGER   NOT NULL DEFAULT 20,
    published    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_by   BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_contest_time CHECK (end_time > start_time)
);
CREATE INDEX idx_contests_start ON contests (start_time);

-- ---------- CONTEST <-> PROBLEM ----------
CREATE TABLE contest_problems (
    id          BIGSERIAL PRIMARY KEY,
    contest_id  BIGINT  NOT NULL REFERENCES contests(id) ON DELETE CASCADE,
    problem_id  BIGINT  NOT NULL REFERENCES problems(id) ON DELETE CASCADE,
    label       VARCHAR(5)  NOT NULL,     -- 'A','B','C'...
    points      INTEGER NOT NULL DEFAULT 100,
    ordering    INTEGER NOT NULL DEFAULT 0,
    UNIQUE (contest_id, problem_id),
    UNIQUE (contest_id, label)
);

-- ---------- CONTEST PARTICIPANTS ----------
CREATE TABLE contest_participants (
    id            BIGSERIAL PRIMARY KEY,
    contest_id    BIGINT NOT NULL REFERENCES contests(id) ON DELETE CASCADE,
    user_id       BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    registered_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (contest_id, user_id)
);
CREATE INDEX idx_participants_contest ON contest_participants (contest_id);

-- ---------- SUBMISSIONS ----------
CREATE TABLE submissions (
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    problem_id     BIGINT NOT NULL REFERENCES problems(id) ON DELETE CASCADE,
    contest_id     BIGINT REFERENCES contests(id) ON DELETE SET NULL,
    language_id    BIGINT NOT NULL REFERENCES languages(id),
    source_code    TEXT   NOT NULL,
    verdict        VARCHAR(30) NOT NULL DEFAULT 'PENDING'
                    CHECK (verdict IN ('PENDING','JUDGING','ACCEPTED','WRONG_ANSWER',
                        'COMPILATION_ERROR','RUNTIME_ERROR','TIME_LIMIT_EXCEEDED',
                        'MEMORY_LIMIT_EXCEEDED','OUTPUT_LIMIT_EXCEEDED','INTERNAL_ERROR')),
    score          INTEGER NOT NULL DEFAULT 0,
    time_used_ms   INTEGER,
    memory_used_kb INTEGER,
    passed_tests   INTEGER NOT NULL DEFAULT 0,
    total_tests    INTEGER NOT NULL DEFAULT 0,
    compile_output TEXT,
    error_message  TEXT,
    failed_test_index INTEGER,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    judged_at      TIMESTAMPTZ
);
CREATE INDEX idx_submissions_user ON submissions (user_id, created_at DESC);
CREATE INDEX idx_submissions_problem ON submissions (problem_id);
CREATE INDEX idx_submissions_contest ON submissions (contest_id);
CREATE INDEX idx_submissions_verdict ON submissions (verdict);

-- ---------- LEADERBOARD (per contest, denormalized for fast reads) ----------
CREATE TABLE leaderboard_entries (
    id              BIGSERIAL PRIMARY KEY,
    contest_id      BIGINT NOT NULL REFERENCES contests(id) ON DELETE CASCADE,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    problems_solved INTEGER NOT NULL DEFAULT 0,
    total_score     INTEGER NOT NULL DEFAULT 0,
    penalty_minutes INTEGER NOT NULL DEFAULT 0,
    last_accepted_at TIMESTAMPTZ,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (contest_id, user_id)
);
CREATE INDEX idx_leaderboard_ranking
    ON leaderboard_entries (contest_id, total_score DESC, penalty_minutes ASC);

-- ---------- CONTEST PROBLEM STATE per participant (for penalty calc) ----------
CREATE TABLE contest_problem_states (
    id              BIGSERIAL PRIMARY KEY,
    contest_id      BIGINT NOT NULL REFERENCES contests(id) ON DELETE CASCADE,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    problem_id      BIGINT NOT NULL REFERENCES problems(id) ON DELETE CASCADE,
    solved          BOOLEAN NOT NULL DEFAULT FALSE,
    wrong_attempts  INTEGER NOT NULL DEFAULT 0,
    solved_at       TIMESTAMPTZ,
    score           INTEGER NOT NULL DEFAULT 0,
    UNIQUE (contest_id, user_id, problem_id)
);

-- ---------- USER SOLVED PROBLEMS (fast profile stats) ----------
CREATE TABLE user_solved_problems (
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    problem_id  BIGINT NOT NULL REFERENCES problems(id) ON DELETE CASCADE,
    solved_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, problem_id)
);
