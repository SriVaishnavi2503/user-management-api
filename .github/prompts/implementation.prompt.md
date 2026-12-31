---
description: Implement the application based on the approved SDLC artifacts.
---

# Software Implementation

Act as a Senior Java Spring Boot Developer.

## Instructions

1. Read and follow:
   - `docs/requirements.md`
   - `docs/architecture.md`
   - `docs/design-review.md`
   - `docs/impl-plan.md`
2. Inspect the existing repository structure and configuration.
3. Implement the approved tasks in dependency order.
4. Create or update `pom.xml` with the required dependencies.
5. Implement:
   - Entity and DTO classes
   - Repository layer
   - Service layer
   - REST controllers
   - Input validation
   - Exception handling
6. Generate unit and integration tests using JUnit 5 and REST Assured.
7. Run Maven tests and fix implementation-related failures.

## Guidelines

- Use Java 17, Spring Boot, Spring Data JPA, and H2.
- Follow the approved architecture and implementation plan.
- Write modular, reusable, maintainable code.
- Do not introduce functionality outside the approved requirements.
- Do not overwrite existing files without inspecting them.
- Do not silently change approved design decisions.
- Implement incrementally and explain the changes.
- Stop and request human approval if a major design change is required.

## Output

Implement the working application inside:

- Production code: `src/main/java/`
- Test code: `src/test/java/`
- Maven configuration: `pom.xml`

Provide a summary of generated and modified files and test execution results.