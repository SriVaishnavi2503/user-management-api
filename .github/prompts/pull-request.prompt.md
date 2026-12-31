---
name: pull-request
description: Prepare final pull request documentation for the user management API project.
---

# Pull Request Preparation

Read the following project documents:
- docs/requirements.md
- docs/architecture.md
- docs/design-review.md
- docs/impl-plan.md
- docs/code-review.md
- docs/verification-report.md
- docs/dependency-security-review.md

Prepare the final pull request documentation.

## Required sections

1. **Summary**
   - Provide 2–3 sentences describing the project and its purpose.

2. **Changes Made**
   - List all added and modified files.
   - Explain the purpose of each major change.

3. **Test Evidence**
   - Include actual Maven verification results.
   - Report the 14 passing tests and zero failures.
   - Do not invent CI results or links.

4. **Known Limitations**
   - Document remaining dependency-security findings.
   - Mention that OSS Index supplemental analysis remains unresolved.
   - Clearly distinguish known limitations from resolved issues.

5. **Reviewer Checklist**
   - Include a checklist covering implementation, API behavior, testing, documentation, and dependency security.

## Additional requirements

- Prepare an appropriate changelog entry.
- Preserve the approved architecture and API contract.
- Do not add authentication or authorization.
- Do not modify application code or dependencies.
- Do not claim that a pull request has been created.
- Do not push code or create a GitHub pull request without explicit human approval.

Save the completed document as docs/pull-request.md.

Wait for human review and approval.