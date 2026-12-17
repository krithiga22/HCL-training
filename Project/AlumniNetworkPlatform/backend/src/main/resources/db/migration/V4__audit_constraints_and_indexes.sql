-- =========================================================
-- V4: Audit Database Corrections
--     - Missing CHECK constraints matching Java enums & DTO bounds
--     - Query-driven composite indexes for repository lookups/sorts
--     - Compatible with both MySQL 8.0+ and H2 MODE=MySQL
--     - Preserves all existing V1-V3 migrations and existing data
-- =========================================================

-- -------------------------
-- 1. CHECK CONSTRAINTS
-- -------------------------
ALTER TABLE users
    ADD CONSTRAINT chk_users_account_status
    CHECK (account_status IN ('PENDING_VERIFICATION', 'ACTIVE', 'REJECTED', 'SUSPENDED'));

ALTER TABLE alumni_verifications
    ADD CONSTRAINT chk_av_status
    CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'));

ALTER TABLE alumni_verifications
    ADD CONSTRAINT chk_av_grad_year
    CHECK (graduation_year BETWEEN 1950 AND 2100);

ALTER TABLE profiles
    ADD CONSTRAINT chk_profiles_grad_year
    CHECK (graduation_year IS NULL OR (graduation_year BETWEEN 1950 AND 2100));

ALTER TABLE educations
    ADD CONSTRAINT chk_educations_start_year
    CHECK (start_year IS NULL OR (start_year BETWEEN 1950 AND 2100));

ALTER TABLE educations
    ADD CONSTRAINT chk_educations_end_year
    CHECK (end_year IS NULL OR (end_year BETWEEN 1950 AND 2100));

ALTER TABLE experiences
    ADD CONSTRAINT chk_experiences_current_end
    CHECK (is_current = FALSE OR end_date IS NULL);

ALTER TABLE events
    ADD CONSTRAINT chk_events_status
    CHECK (status IN ('DRAFT', 'PENDING_REVIEW', 'CHANGES_REQUESTED', 'APPROVED', 'REJECTED', 'PUBLISHED', 'CANCELLED'));

ALTER TABLE event_reviews
    ADD CONSTRAINT chk_event_reviews_decision
    CHECK (decision IN ('APPROVED', 'REJECTED', 'CHANGES_REQUESTED'));

ALTER TABLE event_rsvps
    ADD CONSTRAINT chk_event_rsvps_status
    CHECK (status IN ('CONFIRMED', 'CANCELLED'));

ALTER TABLE jobs
    ADD CONSTRAINT chk_jobs_status
    CHECK (status IN ('OPEN', 'CLOSED'));

ALTER TABLE jobs
    ADD CONSTRAINT chk_jobs_employment_type
    CHECK (employment_type IN ('FULL_TIME', 'PART_TIME', 'INTERNSHIP', 'CONTRACT'));

ALTER TABLE job_applications
    ADD CONSTRAINT chk_job_apps_status
    CHECK (status IN ('APPLIED', 'SHORTLISTED', 'REJECTED', 'WITHDRAWN'));

ALTER TABLE referral_requests
    ADD CONSTRAINT chk_referrals_status
    CHECK (status IN ('PENDING', 'APPROVED', 'DECLINED'));

ALTER TABLE mentorship_requests
    ADD CONSTRAINT chk_mr_status
    CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'COMPLETED', 'CANCELLED'));

ALTER TABLE notifications
    ADD CONSTRAINT chk_notifications_type
    CHECK (type IN ('ALUMNI_VERIFICATION', 'EVENT_UPDATE', 'EVENT_REMINDER', 'JOB_REFERRAL', 'MENTORSHIP_UPDATE', 'GENERAL'));

-- -------------------------
-- 2. COMPOSITE INDEXES
-- -------------------------
CREATE INDEX idx_events_active_date
    ON events (is_deleted, event_date);

CREATE INDEX idx_event_reviews_event_date
    ON event_reviews (event_id, reviewed_at);

CREATE INDEX idx_event_rsvps_event_status_reg
    ON event_rsvps (event_id, status, registered_at);

CREATE INDEX idx_job_apps_job_applied
    ON job_applications (job_id, applied_at);

CREATE INDEX idx_job_apps_applicant_applied
    ON job_applications (applicant_id, applied_at);

CREATE INDEX idx_referrals_job_created
    ON referral_requests (job_id, created_at);

CREATE INDEX idx_referrals_alumni_created
    ON referral_requests (alumni_id, created_at);

CREATE INDEX idx_mentors_active_available
    ON mentors (is_deleted, available);

CREATE INDEX idx_mr_mentor_status_created
    ON mentorship_requests (mentor_id, status, created_at);

CREATE INDEX idx_mr_student_status_created
    ON mentorship_requests (student_id, status, created_at);

CREATE INDEX idx_notifications_inbox
    ON notifications (recipient_id, is_deleted, is_read, created_at);
