-- =========================================================
-- V3: Add soft-delete columns, missing audit timestamps,
--     CHECK constraints, and indexes across all 6 modules
-- =========================================================

-- -------------------------
-- 1. USER MODULE
-- -------------------------
ALTER TABLE users ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE users ADD COLUMN deleted_at TIMESTAMP NULL;
CREATE INDEX idx_users_is_deleted ON users (is_deleted);

ALTER TABLE alumni_verifications ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- -------------------------
-- 2. PROFILE MODULE
-- -------------------------
ALTER TABLE profiles ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE profiles ADD COLUMN deleted_at TIMESTAMP NULL;
CREATE INDEX idx_profiles_is_deleted ON profiles (is_deleted);

ALTER TABLE educations ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE educations ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE educations ADD CONSTRAINT chk_educations_years
    CHECK (end_year IS NULL OR start_year IS NULL OR end_year >= start_year);

ALTER TABLE experiences ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE experiences ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE experiences ADD CONSTRAINT chk_experiences_dates
    CHECK (end_date IS NULL OR end_date >= start_date);

ALTER TABLE skills ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE skills ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE privacy_settings ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE privacy_settings ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- -------------------------
-- 3. EVENT MODULE
-- -------------------------
ALTER TABLE events ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE events ADD COLUMN deleted_at TIMESTAMP NULL;
ALTER TABLE events ADD CONSTRAINT chk_events_capacity CHECK (capacity > 0);
CREATE INDEX idx_events_is_deleted_status ON events (is_deleted, status, event_date);

-- -------------------------
-- 4. JOB MODULE
-- -------------------------
ALTER TABLE jobs ADD COLUMN employment_type VARCHAR(30) NOT NULL DEFAULT 'FULL_TIME';
ALTER TABLE jobs ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE jobs ADD COLUMN deleted_at TIMESTAMP NULL;
ALTER TABLE jobs ADD CONSTRAINT chk_jobs_min_salary CHECK (min_salary IS NULL OR min_salary >= 0);
ALTER TABLE jobs ADD CONSTRAINT chk_jobs_max_salary CHECK (max_salary IS NULL OR max_salary >= 0);
ALTER TABLE jobs ADD CONSTRAINT chk_jobs_salary_range
    CHECK (min_salary IS NULL OR max_salary IS NULL OR max_salary >= min_salary);
CREATE INDEX idx_jobs_is_deleted_status ON jobs (is_deleted, status);

-- -------------------------
-- 5. MENTORSHIP MODULE
-- -------------------------
ALTER TABLE mentors ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE mentors ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE mentors ADD COLUMN deleted_at TIMESTAMP NULL;
ALTER TABLE mentors ADD CONSTRAINT chk_mentors_experience CHECK (years_of_experience >= 0);
ALTER TABLE mentors ADD CONSTRAINT chk_mentors_max_mentees CHECK (max_mentees > 0);
CREATE INDEX idx_mentors_is_deleted ON mentors (is_deleted);

-- -------------------------
-- 6. NOTIFICATION MODULE
-- -------------------------
ALTER TABLE notifications ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE notifications ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE notifications ADD COLUMN deleted_at TIMESTAMP NULL;
CREATE INDEX idx_notifications_user_active ON notifications (recipient_id, is_deleted, is_read);
