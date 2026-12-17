# Alumni Network Platform – ER Diagram & 3NF Normalization Guide

This document describes the **18-table relational database schema** (`alumni_network_db`) managed by Flyway migrations (`V1`–`V4`) and demonstrates how the design satisfies **1NF, 2NF, and 3NF**.

---

## 1. Entity–Relationship Diagram (Mermaid)

```mermaid
erDiagram
    users ||--o{ user_roles : "has"
    roles ||--o{ user_roles : "assigned to"
    users ||--o| alumni_verifications : "submits"
    users ||--o{ alumni_verifications : "reviews (reviewed_by)"

    users ||--o| profiles : "owns"
    profiles ||--o| privacy_settings : "configures"
    profiles ||--o{ educations : "has"
    profiles ||--o{ experiences : "has"
    profiles ||--o{ skills : "has"

    users ||--o{ events : "creates (created_by)"
    events ||--o{ event_reviews : "reviewed in"
    users ||--o{ event_reviews : "reviews (reviewer_id)"
    events ||--o{ event_rsvps : "receives"
    users ||--o{ event_rsvps : "registers"

    users ||--o{ jobs : "posts (posted_by)"
    jobs ||--o{ job_applications : "receives"
    users ||--o{ job_applications : "applies (applicant_id)"
    jobs ||--o{ referral_requests : "has"
    users ||--o{ referral_requests : "requests (requester_id)"
    users ||--o{ referral_requests : "refers (alumni_id)"

    users ||--o| mentors : "registers as"
    mentors ||--o{ mentorship_requests : "receives"
    users ||--o{ mentorship_requests : "requests (student_id)"

    users ||--o{ notifications : "receives (recipient_id)"

    users {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR account_status
        BOOLEAN enabled
        BOOLEAN is_deleted
        TIMESTAMP deleted_at
    }

    roles {
        BIGINT id PK
        VARCHAR name UK
    }

    user_roles {
        BIGINT user_id PK,FK
        BIGINT role_id PK,FK
    }

    alumni_verifications {
        BIGINT id PK
        BIGINT user_id UK,FK
        INT graduation_year
        VARCHAR department
        VARCHAR roll_number
        VARCHAR status
        BIGINT reviewed_by FK
    }

    profiles {
        BIGINT id PK
        BIGINT user_id UK,FK
        VARCHAR headline
        VARCHAR department
        INT graduation_year
        VARCHAR current_company
        BOOLEAN is_deleted
    }

    privacy_settings {
        BIGINT id PK
        BIGINT profile_id UK,FK
        BOOLEAN show_email
        BOOLEAN show_phone
        BOOLEAN show_company
        BOOLEAN show_location
        BOOLEAN show_linkedin
    }

    educations {
        BIGINT id PK
        BIGINT profile_id FK
        VARCHAR institution
        VARCHAR degree
        INT start_year
        INT end_year
    }

    experiences {
        BIGINT id PK
        BIGINT profile_id FK
        VARCHAR company
        VARCHAR title
        DATE start_date
        DATE end_date
        BOOLEAN is_current
    }

    skills {
        BIGINT id PK
        BIGINT profile_id FK
        VARCHAR name
        VARCHAR proficiency
    }

    events {
        BIGINT id PK
        BIGINT created_by FK
        VARCHAR title
        TIMESTAMP event_date
        VARCHAR location
        INT capacity
        VARCHAR status
        BOOLEAN is_deleted
    }

    event_reviews {
        BIGINT id PK
        BIGINT event_id FK
        BIGINT reviewer_id FK
        VARCHAR decision
        VARCHAR comments
    }

    event_rsvps {
        BIGINT id PK
        BIGINT event_id FK
        BIGINT user_id FK
        VARCHAR status
        TIMESTAMP registered_at
    }

    jobs {
        BIGINT id PK
        BIGINT posted_by FK
        VARCHAR title
        VARCHAR company
        DECIMAL min_salary
        DECIMAL max_salary
        VARCHAR employment_type
        VARCHAR status
        BOOLEAN is_deleted
    }

    job_applications {
        BIGINT id PK
        BIGINT job_id FK
        BIGINT applicant_id FK
        VARCHAR resume_url
        VARCHAR status
    }

    referral_requests {
        BIGINT id PK
        BIGINT job_id FK
        BIGINT requester_id FK
        BIGINT alumni_id FK
        VARCHAR status
    }

    mentors {
        BIGINT id PK
        BIGINT user_id UK,FK
        VARCHAR expertise_area
        INT years_of_experience
        INT max_mentees
        BOOLEAN available
        BOOLEAN is_deleted
    }

    mentorship_requests {
        BIGINT id PK
        BIGINT mentor_id FK
        BIGINT student_id FK
        VARCHAR topic
        VARCHAR status
    }

    notifications {
        BIGINT id PK
        BIGINT recipient_id FK
        VARCHAR type
        VARCHAR title
        VARCHAR message
        BOOLEAN is_read
        BOOLEAN is_deleted
    }
```

---

## 2. How This Design Satisfies 1NF, 2NF, and 3NF

### First Normal Form (1NF)
- Every table has a primary key (`id` or composite `(user_id, role_id)`).
- Every column stores a single atomic value — no comma-separated lists:
  - User roles are stored in `roles` + `user_roles` instead of `"ADMIN,ALUMNI"`.
  - Skills, educations, and work experiences are separated into `skills`, `educations`, and `experiences`.

### Second Normal Form (2NF)
- All tables are in 1NF, and no non-key attribute depends on only part of a composite key:
  - `user_roles` has composite PK `(user_id, role_id)` and stores **no** user or role attributes (`email`, `name`).
  - Interaction tables (`event_rsvps`, `job_applications`, `referral_requests`) use surrogate PK `id` with unique business keys (`(event_id, user_id)`, `(job_id, applicant_id)`, `(job_id, requester_id)`) and store only attributes about that specific interaction (`status`, `applied_at`, `cover_note`).

### Third Normal Form (3NF)
- Every non-key column depends **only on the primary key of its own table** (zero transitive dependencies):
  - `job_applications` stores `job_id` and `applicant_id` — **never** `job_title`, `company`, or `applicant_email`.
  - `events` stores `created_by` — **never** `creator_name` or `creator_email`.
  - `mentorship_requests` stores `mentor_id` and `student_id` — **never** copies mentor expertise or student contact info.
  - Changing a user's `full_name` or `email` in `users` automatically reflects everywhere via `JOIN` with zero update anomalies.
