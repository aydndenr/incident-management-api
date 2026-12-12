# Incident Management API

A RESTful backend application for managing incidents
and their lifecycle using modern Java and Spring Boot.

## Technology Stack

- Java 21
- Spring Boot 4.0.10
- Spring MVC
- Spring Data JPA
- PostgreSQL
- Flyway
- Jakarta Bean Validation
- Maven
- Docker Compose
- JUnit 5
- Mockito
- MockMvc

## Architecture

The application follows a layered architecture:

Controller -> Service -> Repository -> PostgreSQL

Business rules are encapsulated within the domain model.
DTOs separate API contracts from persistence entities.

## Features

- Create incidents
- Retrieve all incidents
- Retrieve incidents by ID
- Manage incident status transitions
- Assign incident severity
- Validate incoming requests
- Manage database schema with Flyway
- Transaction management
- Optimistic locking
- Automatic UTC timestamps
- Exception handling

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/incidents | List incidents |
| GET | /api/incidents/{id} | Retrieve an incident |
| POST | /api/incidents | Create an incident |
| PATCH | /api/incidents/{id}/status | Change status |

## Incident Lifecycle

| Current Status | Allowed Target Statuses |
|----------------|-------------------------|
| OPEN | ACKNOWLEDGED, CANCELLED |
| ACKNOWLEDGED | IN_PROGRESS, CANCELLED |
| IN_PROGRESS | RESOLVED, CANCELLED |
| RESOLVED | IN_PROGRESS, CLOSED |
| CLOSED | None |
| CANCELLED | None |

## Severity Levels

- LOW
- MEDIUM
- HIGH
- CRITICAL

## Example Request

POST /api/incidents

    {
        "name": "Payment service outage",
        "description": "Payments are failing.",
        "severity": "CRITICAL"
    }

## Running Locally

Prerequisites:

- Java 21
- Docker Desktop
- Docker Compose
Create a `.env` file in the project root:

    DB_PASSWORD=your_local_password

Load the environment variable in PowerShell:

    $env:DB_PASSWORD=(Get-Content .env | Where-Object { $_ -match '^DB_PASSWORD=' }) -replace '^DB_PASSWORD=',''
Start database services:

    docker compose up -d

Start the application:

    .\mvnw.cmd spring-boot:run

Run tests:

    .\mvnw.cmd test

## Roadmap

- Domain unit tests
- Integration tests
- Pagination and sorting
- Advanced filtering
- Standardized API error responses
- OpenAPI documentation
- Authentication and authorization
- CI/CD pipeline

## Project Status

Active development.

This project is designed to demonstrate modern Java,
Spring Boot and backend engineering practices.