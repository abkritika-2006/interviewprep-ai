-- ============================================================
--  InterviewPrep.AI  –  PostgreSQL Schema
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE users (
    id            UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    name          VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(50)  NOT NULL DEFAULT 'USER',   -- USER | ADMIN
    created_at    TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- ── Resumes ──────────────────────────────────────────────────
CREATE TABLE resumes (
    id              UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    file_name       VARCHAR(255),
    raw_text        TEXT        NOT NULL,
    target_role     VARCHAR(255),
    overall_score   INT,
    ats_score       INT,
    analysis_json   JSONB,          -- full AI analysis stored as JSON
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- ── DSA Problems ─────────────────────────────────────────────
CREATE TABLE dsa_problems (
    id          SERIAL      PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    category    VARCHAR(100) NOT NULL,   -- Arrays | Trees | Graphs | DP …
    difficulty  VARCHAR(20)  NOT NULL,   -- Easy | Medium | Hard
    link        VARCHAR(500),
    is_default  BOOLEAN     NOT NULL DEFAULT FALSE   -- seeded platform problems
);

-- ── User Problem Progress ─────────────────────────────────────
CREATE TABLE user_problem_progress (
    id          UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id     UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    problem_id  INT         NOT NULL REFERENCES dsa_problems(id) ON DELETE CASCADE,
    status      VARCHAR(20) NOT NULL DEFAULT 'UNSOLVED',  -- UNSOLVED | ATTEMPTED | SOLVED
    notes       TEXT,
    solved_at   TIMESTAMP,
    updated_at  TIMESTAMP   NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, problem_id)
);

-- ── Interview Sessions ────────────────────────────────────────
CREATE TABLE interview_sessions (
    id              UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    mode            VARCHAR(50) NOT NULL,   -- BEHAVIORAL | TECHNICAL | SYSTEM_DESIGN
    target_role     VARCHAR(255),
    started_at      TIMESTAMP   NOT NULL DEFAULT NOW(),
    ended_at        TIMESTAMP,
    score           INT,
    feedback_json   JSONB
);

-- ── Interview Messages ────────────────────────────────────────
CREATE TABLE interview_messages (
    id              UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    session_id      UUID        NOT NULL REFERENCES interview_sessions(id) ON DELETE CASCADE,
    role            VARCHAR(20) NOT NULL,   -- USER | ASSISTANT
    content         TEXT        NOT NULL,
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- ── Roadmaps ──────────────────────────────────────────────────
CREATE TABLE roadmaps (
    id              UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_role     VARCHAR(255) NOT NULL,
    level           VARCHAR(50)  NOT NULL,   -- ENTRY | MID | SENIOR
    timeline_months INT          NOT NULL,
    roadmap_json    JSONB        NOT NULL,
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- ── Seed: default DSA problems ────────────────────────────────
INSERT INTO dsa_problems (name, category, difficulty, link, is_default) VALUES
('Two Sum',                                      'Arrays',   'Easy',   'https://leetcode.com/problems/two-sum/', TRUE),
('Longest Substring Without Repeating Characters','Strings',  'Medium', 'https://leetcode.com/problems/longest-substring-without-repeating-characters/', TRUE),
('Merge Intervals',                              'Arrays',   'Medium', 'https://leetcode.com/problems/merge-intervals/', TRUE),
('Binary Tree Level Order Traversal',            'Trees',    'Medium', 'https://leetcode.com/problems/binary-tree-level-order-traversal/', TRUE),
('Climbing Stairs',                              'DP',       'Easy',   'https://leetcode.com/problems/climbing-stairs/', TRUE),
('Number of Islands',                            'Graphs',   'Medium', 'https://leetcode.com/problems/number-of-islands/', TRUE),
('LRU Cache',                                    'Design',   'Medium', 'https://leetcode.com/problems/lru-cache/', TRUE),
('Trapping Rain Water',                          'Arrays',   'Hard',   'https://leetcode.com/problems/trapping-rain-water/', TRUE),
('Word Break',                                   'DP',       'Medium', 'https://leetcode.com/problems/word-break/', TRUE),
('Course Schedule',                              'Graphs',   'Medium', 'https://leetcode.com/problems/course-schedule/', TRUE);
