---
description: Create a prioritised implementation plan from the approved architecture.
---

# Implementation Planning

Act as a Technical Lead.

## Instructions

1. Read:
   - `docs/requirements.md`
   - `docs/architecture.md`
   - `docs/design-review.md`
2. Identify the approved architecture and any accepted design changes.
3. Break the implementation into small, manageable tasks.
4. Arrange tasks in dependency order.
5. For each task, specify:
   - Task description
   - Files or components involved
   - Dependencies
   - Expected outcome
   - Related test cases
6. Identify blockers, risks, and tasks requiring clarification.

## Output

Generate `docs/impl-plan.md` containing:

- Implementation Overview
- Prioritised Task List
- Task Dependencies
- Files and Components Involved
- Testing Activities
- Blockers and Risks

## Guidelines

- Follow the approved requirements and architecture.
- Use Java 17, Spring Boot, Maven, Spring Data JPA, and H2.
- Include unit and integration testing tasks.
- Keep tasks specific, achievable, and dependency-ordered.
- Do not generate implementation code.
- Wait for human approval before implementation.