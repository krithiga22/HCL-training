# AI Usage Log – Alumni Network Platform

This file documents AI-assisted architecture planning, code generation, manual verification, test results, and corrections made throughout the project.

## Phase 1: Initial Microservices Skeleton
- **Initial Setup:** Created the `AlumniNetworkPlatform` directory tree and initialized `backend/user-service` with Spring Boot `3.4.4`.
- **Verification:** Ran `mvn clean verify` on `user-service` (`Tests run: 1, Failures: 0, Errors: 0`).

## Phase 2: Conversion to Modular Monolithic Architecture + MySQL + Flyway
- **Architecture Change:** Converted from 7 separate microservice folders to a single Spring Boot Maven application (`backend/pom.xml`, `AlumniApplication.java`, port `8080`) with 6 logically isolated business modules (`user`, `profile`, `event`, `job`, `mentorship`, `notification`) and 1 shared MySQL database (`alumni_network_db`).
- **Database Schema:** Created Flyway migrations (`V1__init_schema.sql` for 18 tables + `V2__seed_roles.sql` for 4 roles) with `spring.jpa.hibernate.ddl-auto=validate`.
- **Verification:**
  - `mvn clean verify` (using H2 `MODE=MySQL` + Flyway + `ddl-auto=validate`) passed 4/4 tests (`AlumniApplicationTests`, `UserRepositoryTest`) and generated the JaCoCo report.
  - Live MySQL startup probe reached `MySQL80` on `localhost:3306` and reported `SQL State 28000 / Error Code 1045: Access denied for user 'root'@'localhost'` because `DB_PASSWORD` was not set in the session environment.
