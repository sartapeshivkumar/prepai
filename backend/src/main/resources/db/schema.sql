-- PrepAI Normalized PostgreSQL Schema
-- Reference DDL matching JPA entities (Hibernate ddl-auto=update also manages schema creation).

CREATE TABLE IF NOT EXISTS job_roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    core_skills TEXT,
    avg_salary_range VARCHAR(80),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    reset_token VARCHAR(128),
    reset_token_expiry TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    job_role_id BIGINT REFERENCES job_roles(id) ON DELETE SET NULL,
    experience_level VARCHAR(40) DEFAULT 'Fresher',
    bio TEXT,
    skills TEXT,
    education VARCHAR(200),
    github_url VARCHAR(255),
    linkedin_url VARCHAR(255),
    daily_goal_minutes INT NOT NULL DEFAULT 60,
    theme_preference VARCHAR(16) DEFAULT 'light',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS resumes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(120),
    file_size_bytes BIGINT,
    extracted_text TEXT,
    detected_skills TEXT,
    missing_skills TEXT,
    projects_summary TEXT,
    experience_summary TEXT,
    improvement_suggestions TEXT,
    recommended_roles TEXT,
    compatibility_score INT NOT NULL DEFAULT 0,
    jd_match_score INT,
    jd_text TEXT,
    jd_missing_keywords TEXT,
    ai_mode VARCHAR(20) NOT NULL DEFAULT 'MOCK',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS interview_sessions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    job_role_id BIGINT REFERENCES job_roles(id) ON DELETE SET NULL,
    role_name VARCHAR(100) NOT NULL,
    experience_level VARCHAR(40) NOT NULL,
    difficulty VARCHAR(30) NOT NULL,
    interview_type VARCHAR(40) NOT NULL,
    total_questions INT NOT NULL,
    answered_questions INT NOT NULL DEFAULT 0,
    average_score DOUBLE PRECISION,
    status VARCHAR(30) NOT NULL DEFAULT 'IN_PROGRESS',
    summary_feedback TEXT,
    ai_mode VARCHAR(20) NOT NULL DEFAULT 'MOCK',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS interview_questions (
    id BIGSERIAL PRIMARY KEY,
    session_id BIGINT REFERENCES interview_sessions(id) ON DELETE CASCADE,
    question_order INT NOT NULL DEFAULT 1,
    technology VARCHAR(100) NOT NULL,
    role_name VARCHAR(100),
    experience_level VARCHAR(40),
    difficulty VARCHAR(30) NOT NULL,
    interview_type VARCHAR(40) NOT NULL,
    question_text TEXT NOT NULL,
    sample_answer TEXT,
    explanation TEXT,
    is_bank_question BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS candidate_answers (
    id BIGSERIAL PRIMARY KEY,
    question_id BIGINT NOT NULL REFERENCES interview_questions(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    answer_text TEXT NOT NULL,
    input_mode VARCHAR(20) NOT NULL DEFAULT 'TEXT',
    duration_seconds INT,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ai_feedback (
    id BIGSERIAL PRIMARY KEY,
    candidate_answer_id BIGINT NOT NULL UNIQUE REFERENCES candidate_answers(id) ON DELETE CASCADE,
    score DOUBLE PRECISION NOT NULL,
    strengths TEXT,
    weaknesses TEXT,
    improvement_suggestions TEXT,
    ideal_answer TEXT,
    grammar_feedback TEXT,
    fluency_score DOUBLE PRECISION,
    structure_score DOUBLE PRECISION,
    ai_mode VARCHAR(20) NOT NULL DEFAULT 'MOCK',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS coding_problems (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    slug VARCHAR(160) NOT NULL UNIQUE,
    difficulty VARCHAR(20) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    constraints_text TEXT,
    examples_json TEXT,
    starter_code TEXT NOT NULL,
    solution_hints TEXT,
    test_cases_json TEXT NOT NULL,
    expected_keywords TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS coding_submissions (
    id BIGSERIAL PRIMARY KEY,
    problem_id BIGINT NOT NULL REFERENCES coding_problems(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    language VARCHAR(30) NOT NULL DEFAULT 'JAVA',
    source_code TEXT NOT NULL,
    custom_input TEXT,
    status VARCHAR(40) NOT NULL,
    passed_test_cases INT NOT NULL DEFAULT 0,
    total_test_cases INT NOT NULL DEFAULT 0,
    execution_output TEXT,
    execution_mode VARCHAR(30) NOT NULL DEFAULT 'MOCK_SANDBOX',
    runtime_ms INT,
    memory_kb INT,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS learning_roadmaps (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(180) NOT NULL,
    target_role VARCHAR(100) NOT NULL,
    duration_days INT NOT NULL,
    focus_areas TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS learning_progress (
    id BIGSERIAL PRIMARY KEY,
    roadmap_id BIGINT NOT NULL REFERENCES learning_roadmaps(id) ON DELETE CASCADE,
    day_number INT NOT NULL,
    topic_title VARCHAR(160) NOT NULL,
    category VARCHAR(80),
    description TEXT,
    resources TEXT,
    estimated_minutes INT NOT NULL DEFAULT 60,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    notes TEXT,
    completed_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_interview_sessions_user ON interview_sessions(user_id);
CREATE INDEX IF NOT EXISTS idx_interview_questions_session ON interview_questions(session_id);
CREATE INDEX IF NOT EXISTS idx_interview_questions_bank ON interview_questions(is_bank_question, technology);
CREATE INDEX IF NOT EXISTS idx_resumes_user ON resumes(user_id);
CREATE INDEX IF NOT EXISTS idx_coding_submissions_user ON coding_submissions(user_id);
CREATE INDEX IF NOT EXISTS idx_learning_roadmaps_user ON learning_roadmaps(user_id);
CREATE INDEX IF NOT EXISTS idx_learning_progress_roadmap ON learning_progress(roadmap_id);
