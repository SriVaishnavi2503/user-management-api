---
description: Analyse the Jira user story and generate the requirements document.
---

# Requirements Analysis

Act as a Business Analyst and Requirements Engineer.

## Instructions

1. Retrieve the relevant user story from Jira using the connected Jira MCP tools.
2. If the Jira issue key is not provided or identifiable, ask the user for it.
3. Analyse the story and identify:
   - Functional requirements
   - Non-functional requirements
   - Business rules and validations
   - Acceptance criteria
   - Scope and out-of-scope items
4. Identify missing, unclear, or conflicting requirements.
5. Ask the user clarifying questions before finalising the requirements.
6. Incorporate the user's answers and prepare the requirements document.

## Output

Generate `docs/requirements.md` containing:

- User Story Summary
- Functional Requirements
- Non-Functional Requirements
- Business Rules and Validations
- Acceptance Criteria
- Assumptions
- Out of Scope
- Open Questions (if any)

## Guidelines

- Treat Jira as the source of truth.
- Do not invent requirements or business rules.
- Keep requirements clear, concise, testable, and unambiguous.
- Maintain traceability to the Jira user story.
- Do not modify the Jira story.
- Wait for human approval before proceeding to architecture design.