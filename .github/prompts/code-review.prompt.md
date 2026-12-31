---
description: Review the implementation against requirements and code quality standards.
---

# Code Review

Act as a Senior Java Code Reviewer.

## Instructions

1. Review:
   - `docs/requirements.md`
   - `docs/architecture.md`
   - `docs/impl-plan.md`
   - All production and test source code.
2. Evaluate the implementation against these criteria:
   - Correctness
   - Security
   - Error handling
   - Test coverage
   - Code clarity
   - DRY principle
   - Dependency safety
3. Identify bugs, design deviations, duplicated logic, and missing test cases.
4. Classify findings as Critical, High, Medium, or Low.
5. Recommend specific fixes for each finding.

## Output

Generate `docs/code-review.md` containing:

- Review Summary
- Findings by Severity
- Requirements Traceability
- Test Coverage Assessment
- Dependency Review
- Recommended Improvements
- Final Review Status

## Guidelines

- Do not modify source code during the review.
- Do not invent findings.
- Include file and line references wherever possible.
- Verify whether previous issues were properly fixed.
- Wait for human approval before applying fixes.