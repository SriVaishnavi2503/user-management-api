# Project Instructions

## Project Overview

This project implements REST APIs for administrator user management based on the user story maintained in Jira.

Jira is the source of truth for business requirements.

## Technology Stack

- Java 17
- Spring Boot
- Maven
- Spring Data JPA
- H2 Database
- TestNG
- REST Assured

## Development Guidelines

- Follow clean code principles and maintain a modular project structure.
- Apply appropriate object-oriented design principles.
- Separate controller, service, repository, entity, DTO, and exception-handling responsibilities.
- Use meaningful class, method, and variable names.
- Avoid unnecessary dependencies and duplicated code.
- Implement appropriate input validation and exception handling.
- Follow REST API conventions and appropriate HTTP status codes.
- Write automated tests for implemented functionality.

## Requirement and Design Traceability

- Use the Jira user story as the source of business requirements.
- Follow the approved requirements and architecture documents.
- Do not introduce functionality outside the agreed scope without approval.
- Communicate assumptions and missing requirements instead of inventing business rules.

## Project Scope

The application supports administrator user-management operations:

- Create users.
- Retrieve users by ID.
- Retrieve all users.
- Filter users by role.
- Update users.
- Delete users.
- Validate mandatory fields and email format.
- Prevent duplicate email addresses.

Authentication, authorization, password management, email notifications, and frontend development are outside the current scope.

## Human Approval

- Treat generated requirements, architecture, and implementation plans as proposals until approved.
- Do not proceed past mandatory review checkpoints without human approval.
- Do not create or merge pull requests without explicit authorization.

## Output Structure

- Production code: `src/main/java/`
- Test code: `src/test/java/`
- SDLC documentation: `docs/`
- Maven configuration: `pom.xml`