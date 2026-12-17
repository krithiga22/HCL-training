# Alumni Network Platform – Modular Monolithic Architecture

A full-stack **Alumni Network Platform** built with **Java 21, Spring Boot (Modular Monolith), Flyway, MySQL 8.0, React, TypeScript, Vite, and Tailwind CSS**.

## Architecture Overview

The backend runs as **one Spring Boot application** (`backend/`, port `8080`) backed by **one MySQL database** (`alumni_network_db`), organized into six logically separated business modules:

1. **User Module** (`com.alumni.user`) — Authentication, JWT, BCrypt, roles, alumni verification
2. **Profile Module** (`com.alumni.profile`) — Profiles, education, experience, skills, privacy settings, directory
3. **Event Module** (`com.alumni.event`) — Event lifecycle, reviewer approval workflow, RSVP & capacity
4. **Job Module** (`com.alumni.job`) — Job postings, applications, alumni referrals
5. **Mentorship Module** (`com.alumni.mentorship`) — Mentor profiles, mentorship requests & status tracking
6. **Notification Module** (`com.alumni.notification`) — In-application notifications

## Project Structure

- `backend/` — Single Spring Boot Maven project (`pom.xml`, `src/`, Flyway `db/migration/`)
- `frontend/` — React + TypeScript + Vite + Tailwind CSS client application
- `docs/` — Architecture diagrams, database ERDs, API documentation, test reports, and ADRs
- `AI-USAGE.md` — Log of AI assistance, verification, and architectural decisions
