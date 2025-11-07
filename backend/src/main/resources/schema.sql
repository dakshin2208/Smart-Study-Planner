-- Smart Study Planner Database Schema

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Study plans table
CREATE TABLE IF NOT EXISTS study_plans (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    exam_date DATE NOT NULL,
    daily_study_hours DECIMAL(4,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) DEFAULT 'ACTIVE'
);

-- Subjects table
CREATE TABLE IF NOT EXISTS subjects (
    id BIGSERIAL PRIMARY KEY,
    study_plan_id BIGINT REFERENCES study_plans(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    total_chapters INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Chapters table
CREATE TABLE IF NOT EXISTS chapters (
    id BIGSERIAL PRIMARY KEY,
    subject_id BIGINT REFERENCES subjects(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    chapter_number INTEGER NOT NULL,
    estimated_hours DECIMAL(4,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    completed_at TIMESTAMP,
    UNIQUE(subject_id, chapter_number)
);

-- Daily schedules table
CREATE TABLE IF NOT EXISTS daily_schedules (
    id BIGSERIAL PRIMARY KEY,
    study_plan_id BIGINT REFERENCES study_plans(id) ON DELETE CASCADE,
    date DATE NOT NULL,
    subject_id BIGINT REFERENCES subjects(id) ON DELETE CASCADE,
    chapter_id BIGINT REFERENCES chapters(id) ON DELETE CASCADE,
    scheduled_hours DECIMAL(4,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    UNIQUE(study_plan_id, date, chapter_id)
);

-- Study sessions table
CREATE TABLE IF NOT EXISTS study_sessions (
    id BIGSERIAL PRIMARY KEY,
    daily_schedule_id BIGINT REFERENCES daily_schedules(id) ON DELETE CASCADE,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    actual_hours DECIMAL(4,2),
    notes TEXT
);

-- Study timer sessions table
CREATE TABLE IF NOT EXISTS study_timer_sessions (
    id BIGSERIAL PRIMARY KEY,
    daily_schedule_id BIGINT REFERENCES daily_schedules(id) ON DELETE CASCADE,
    start_time TIMESTAMP NOT NULL,
    paused_at TIMESTAMP,
    duration_minutes INTEGER DEFAULT 25,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Revision schedules table
CREATE TABLE IF NOT EXISTS revision_schedules (
    id BIGSERIAL PRIMARY KEY,
    chapter_id BIGINT REFERENCES chapters(id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    first_review_date DATE NOT NULL,
    next_review_date DATE NOT NULL,
    review_count INTEGER DEFAULT 0,
    interval_days INTEGER NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- Study streaks table
CREATE TABLE IF NOT EXISTS study_streaks (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    study_plan_id BIGINT REFERENCES study_plans(id) ON DELETE CASCADE,
    current_streak INTEGER DEFAULT 0,
    longest_streak INTEGER DEFAULT 0,
    last_study_date DATE,
    total_study_days INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, study_plan_id)
);

-- Study statistics table
CREATE TABLE IF NOT EXISTS study_statistics (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    study_plan_id BIGINT REFERENCES study_plans(id) ON DELETE CASCADE,
    date DATE NOT NULL,
    hours_studied DECIMAL(5,2) DEFAULT 0,
    chapters_completed INTEGER DEFAULT 0,
    sessions_count INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, study_plan_id, date)
);

-- Indexes for better performance
CREATE INDEX IF NOT EXISTS idx_study_plans_user_id ON study_plans(user_id);
CREATE INDEX IF NOT EXISTS idx_subjects_study_plan_id ON subjects(study_plan_id);
CREATE INDEX IF NOT EXISTS idx_chapters_subject_id ON chapters(subject_id);
CREATE INDEX IF NOT EXISTS idx_daily_schedules_study_plan_id ON daily_schedules(study_plan_id);
CREATE INDEX IF NOT EXISTS idx_daily_schedules_date ON daily_schedules(date);
CREATE INDEX IF NOT EXISTS idx_study_sessions_daily_schedule_id ON study_sessions(daily_schedule_id);
CREATE INDEX IF NOT EXISTS idx_timer_sessions_daily_schedule_id ON study_timer_sessions(daily_schedule_id);
CREATE INDEX IF NOT EXISTS idx_timer_sessions_status ON study_timer_sessions(status);
CREATE INDEX IF NOT EXISTS idx_revision_schedules_chapter_id ON revision_schedules(chapter_id);
CREATE INDEX IF NOT EXISTS idx_revision_schedules_user_id ON revision_schedules(user_id);
CREATE INDEX IF NOT EXISTS idx_revision_schedules_next_review_date ON revision_schedules(next_review_date);
CREATE INDEX IF NOT EXISTS idx_study_streaks_user_id ON study_streaks(user_id);
CREATE INDEX IF NOT EXISTS idx_study_streaks_study_plan_id ON study_streaks(study_plan_id);
CREATE INDEX IF NOT EXISTS idx_study_statistics_user_id ON study_statistics(user_id);
CREATE INDEX IF NOT EXISTS idx_study_statistics_study_plan_id ON study_statistics(study_plan_id);
CREATE INDEX IF NOT EXISTS idx_study_statistics_date ON study_statistics(date);

