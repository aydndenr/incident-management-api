# Project Status

Last reviewed: 2026-12-12

## Objective

Develop a production-oriented Incident Management API
while improving modern Java and Spring Boot skills.

## Current Phase

Domain modeling, persistence and API development.

## Implemented

- Java 21 and Spring Boot 4 project setup
- Layered architecture
- Incident JPA entity
- IncidentStatus enum
- IncidentSeverity enum
- Spring Data JPA repository
- PostgreSQL persistence
- Flyway V1 and V2 migrations
- Create incident endpoint
- List incidents endpoint
- Get incident by ID endpoint
- Change incident status endpoint
- Domain-level status transition rules
- Request DTO validation
- Response DTO mapping
- Transaction management
- JPA optimistic locking
- UTC creation and update timestamps
- HTTP 404 for missing incidents
- HTTP 409 for invalid status transitions
- Initial MockMvc controller tests

## Technical Decisions

- Use constructor injection.
- Use Java records for DTOs.
- Use enum values for status and severity.
- Store enum values as strings in the database.
- Keep status transition rules inside the domain entity.
- Use Flyway for database schema management.
- Use JPA dirty checking for status updates.
- Use @Version for optimistic locking.
- Use OffsetDateTime with UTC timestamps.

## Known Issues and Technical Debt

- Controller test fixtures use "Open" instead of "OPEN".
- Status transition endpoint tests are missing.
- Domain unit tests are missing.
- Request validation tests are missing.
- Service layer depends on HTTP-specific exceptions.
- Optimistic locking conflict handling is missing.
- Updated timestamp may be mapped before JPA flush.
- List endpoint has no pagination or filtering.
- API error responses are not standardized.

## Next Task

Implement unit tests for Incident status transitions.

Acceptance criteria:

- New incidents start with OPEN status.
- Valid transitions are accepted.
- Invalid transitions throw the domain exception.
- CLOSED incidents cannot change status.
- CANCELLED incidents cannot change status.
- Null target status is rejected.
- Tests run without Spring or PostgreSQL.

## Planned Tasks

1. Domain unit tests
2. Status endpoint controller tests
3. Request validation tests
4. Improve exception handling
5. Verify optimistic locking behavior
6. Pagination and sorting
7. Status and severity filtering
8. PostgreSQL integration tests
9. OpenAPI documentation
10. Authentication and authorization
11. CI/CD

## Git Status

- Branch: main
- Remote: origin/main
- Last commit: cb155c1
- Local implementation changes are not yet committed.

## Verification Status

- Last verification: 2026-12-12
- Java 21 compilation: PASSED
- Maven tests: PASSED
- PostgreSQL Docker container: HEALTHY
- Database port conflict: RESOLVED
- Database credentials: Externalized
- Git commit and push: PENDING

## Agent Handoff Rules

- Read AGENTS.md before starting.
- Read this file to understand current progress.
- Inspect source code before implementing changes.
- Provide one manageable learning task at a time.
- Do not complete learning tasks without user approval.
- Update this file after verified development milestones.
- Never commit or push without explicit approval.