---
description: Design the application architecture based on approved requirements.
---

# Architecture Design

Act as a Senior Software Architect.

## Instructions

1. Read `docs/requirements.md`.
2. Analyse the functional and non-functional requirements.
3. Recommend an architecture suitable for the project.
4. Define:
   - Architecture style and technology choices.
   - Application components and their responsibilities.
   - Component interactions and data flow.
   - Database design and entity relationships.
   - REST API structure.
   - Exception handling and validation approach.
5. Identify architectural assumptions, risks, and trade-offs.
6. Include a component diagram and data-flow diagram using Mermaid.

## Output

Generate `docs/architecture.md` containing:

- Architecture Overview
- Technology Decisions
- Component Responsibilities
- Component Diagram
- Data Flow
- Database Design
- API Design
- Assumptions and Risks

## Guidelines

- Follow the approved requirements and repository instructions.
- Use Java 17, Spring Boot, Spring Data JPA, and H2.
- Prefer a simple, modular, maintainable architecture.
- Avoid unnecessary technologies and dependencies.
- Do not implement source code at this stage.
- Ask questions if critical requirements are unclear.
- Wait for human approval before proceeding to design review.