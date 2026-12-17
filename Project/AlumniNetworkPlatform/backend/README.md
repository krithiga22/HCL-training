# Backend – Alumni Network Platform (Modular Monolith)

Single Spring Boot `3.4.4` (Java 21) application running on port **`8080`** and connected to a single MySQL database (**`alumni_network_db`**) managed by Flyway (`V1`–`V4`) with Hibernate `ddl-auto=validate`.

## Modules

- `com.alumni.config` — Application, OpenAPI, and security configuration (`BCryptPasswordEncoder`)
- `com.alumni.common` — Shared base entities (`BaseAuditEntity`, `SoftDeletableEntity`), `GlobalExceptionHandler` (`ProblemDetail`), `PageResponse`, `CorrelationIdFilter`, `PaginationUtils`, `TextUtils`
- `com.alumni.user` — `users`, `roles`, `user_roles`, `alumni_verifications`
- `com.alumni.profile` — `profiles`, `educations`, `experiences`, `skills`, `privacy_settings`
- `com.alumni.event` — `events`, `event_reviews`, `event_rsvps`
- `com.alumni.job` — `jobs`, `job_applications`, `referral_requests`
- `com.alumni.mentorship` — `mentors`, `mentorship_requests`
- `com.alumni.notification` — `notifications`

## REST API Base Paths

- **Users (`/api/v1/users`)**: Register, list/get active users, update, soft delete, role assignment (`ADMIN`), alumni verification submission & review
- **Profiles (`/api/v1/profiles`)**: Profile CRUD + soft delete, directory search/pagination, educations, experiences, skills, privacy settings
- **Events (`/api/v1/events`)**: Event CRUD + soft delete, submit for review, `EVENT_REVIEWER` review & history, publish/cancel, capacity-checked RSVPs
- **Jobs (`/api/v1/jobs`)**: Job CRUD + soft delete, filtered search, job applications & status updates, alumni referral requests & approvals
- **Mentorship (`/api/v1/mentorship`)**: Mentor CRUD + soft delete (`/mentors`), mentorship requests & lifecycle transitions (`/requests`)
- **Notifications (`/api/v1/notifications`)**: Create notification, list/filter per user, unread count, update, mark read / read-all, soft delete

## Soft Delete Behavior

Business entities (`User`, `Profile`, `Event`, `Job`, `Mentor`, `Notification`) use `is_deleted` (`BOOLEAN`) and `deleted_at` (`TIMESTAMP`):
- `DELETE` endpoints set `is_deleted = true` and `deleted_at = Instant.now()` without executing physical SQL `DELETE` statements.
- Default `GET` endpoints return only active (`is_deleted = false`) records.

## MySQL Setup (Windows PowerShell)

1. Create the database (if not relying on `createDatabaseIfNotExist=true`):
   ```sql
   CREATE DATABASE IF NOT EXISTS alumni_network_db;
   ```
2. Set database credentials via environment variables (never hardcode passwords):
   ```powershell
   $env:DB_HOST="localhost"
   $env:DB_PORT="3306"
   $env:DB_NAME="alumni_network_db"
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_mysql_password"
   ```
3. Run the application:
   ```powershell
   cd D:\hcl-training\Project\AlumniNetworkPlatform\backend
   mvn spring-boot:run
   ```
4. Useful endpoints once running:
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - Actuator Health: `http://localhost:8080/actuator/health`

## Run Automated Verification & JaCoCo Report

```powershell
cd D:\hcl-training\Project\AlumniNetworkPlatform\backend
mvn clean verify
```
