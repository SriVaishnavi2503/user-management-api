# Design Review

## Review Summary

The architecture provides a suitable modular monolithic Spring Boot design and covers the stated user-management operations. The separation of controller, service, repository, entity, DTO, and exception-handling components is appropriate for the scope.

The previously Critical, High, Medium, and Low findings have been resolved or narrowed by the approved design decisions:

1. Canonical email storage and database uniqueness are now specified.
2. Updates use PATCH and modify only supplied fields.
3. Deletion is hard delete and returns 204 No Content.
4. Database unique-constraint violations are mapped to 409 Conflict for create and update operations.
5. Retrieval, update, and deletion consistently use 404 for missing IDs.
6. A stable JSON error structure is defined without internal exception details.
7. Roles remain unrestricted strings and role filtering is exact-match.
8. Data-flow diagrams include validation, duplicate, filtering, update, and delete paths.
9. H2 is file-backed for development and in-memory for automated tests.

A few contract details remain open and should be reviewed, but they do not require a new architecture style or additional components.

## Strengths

- A modular monolith is proportionate to the small CRUD scope and avoids unnecessary distributed-system complexity.
- Controller, service, repository, entity, DTO, and exception-handler responsibilities are clearly separated.
- Spring Boot, Spring Data JPA, H2, Jakarta Bean Validation, Maven, TestNG, and REST Assured align with the repository technology stack.
- CRUD operations are traceable to FR-01 through FR-06.
- Required-field, email-format, duplicate-email, and not-found handling are identified.
- The use of response DTOs prevents direct exposure of JPA entities.
- Centralized exception handling and a generic 500 response help maintain consistent error behavior and avoid leaking internal details.
- The architecture identifies several open product decisions instead of silently inventing requirements.

## Findings and Gaps — Resolution Status

### Critical — Canonical email uniqueness

**Resolution:** Store both a display email and a canonical email. The canonical value is trimmed and lowercased, has a unique database constraint, and is used by create and update operations.

**Reason:** This is necessary to prevent both differing-case duplicates and concurrent duplicate inserts.

### High — PATCH update contract

**Resolution:** Updates use `PATCH`. Only fields present in the patch payload are updated.

**Reason:** This avoids overwriting supplied-by-omission fields and provides an unambiguous partial-update contract.

### High — Hard deletion

**Resolution:** Deletion performs a hard delete and returns `204 No Content` when successful.

**Reason:** The approved behavior is explicit and prevents an unsupported soft-delete assumption.

### High — Concurrent duplicate handling

**Resolution:** The service canonicalizes email values, and database unique-constraint violations from create or update operations are mapped to `409 Conflict`.

**Reason:** Application prechecks remain useful but database constraints provide the final concurrent-insert protection.

### Medium — Not-found behavior

**Resolution:** Retrieval, update, and deletion by a nonexistent user ID return `404 Not Found`.

**Reason:** This gives consistent behavior across every ID-based operation.

### Medium — Error response structure

**Resolution:** A centralized JSON error response contains `timestamp`, `status`, `error`, `message`, `path`, and `fieldErrors` when applicable.

**Reason:** A stable contract supports consumers and test cases without exposing internal exception details.

### Medium — Role handling

**Resolution:** Roles remain unrestricted strings. Role filtering uses exact-match comparison, without a fixed allowed-role list.

**Reason:** No business-confirmed role enumeration exists, so introducing one would invent requirements.

### Low — Data-flow coverage

**Resolution:** Mermaid flows now cover validation failures, canonical-email duplicate handling, exact-match filtering, PATCH updates, and hard deletion.

**Reason:** The updated diagrams make success and exception paths explicit for implementation and testing.

### Low — H2 lifecycle configuration

**Resolution:** Development H2 is file-backed and automated-test H2 is in-memory. Production database selection is out of scope.

**Reason:** This provides reproducible test isolation and persistent development state without inventing production infrastructure.

## Risks and Recommendations

| Residual Risk | Impact | Recommendation |
|---|---|---|
| Returning all users can consume significant memory. | Large datasets may produce large responses and increase memory usage. | Pagination is intentionally excluded from the current scope; reconsider it only through a future approved requirements change. |
| Validation limits are technical decisions rather than Jira-originated rules. | They should not be represented as business requirements. | Preserve them as implementation constraints in the architecture and implementation plan. |
| H2 may differ from a future production database. | JPA behavior and operational constraints may differ later. | Limit H2 to approved development/test scope and defer production database selection. |
| Canonical and display email fields can become inconsistent. | The unique canonical value could stop matching the displayed email. | Normalize email on every create and PATCH update; enforce canonical uniqueness. |

## Required Architecture Changes

All previously identified architecture changes have been incorporated:

1. Canonical email storage and database uniqueness.
2. PATCH-only update semantics with supplied-field updates.
3. Hard deletion with `204 No Content`.
4. Unique-constraint mapping to `409 Conflict` for create and update races.
5. Consistent `404 Not Found` handling for missing user IDs.
6. Consistent JSON error structure with timestamp, status, error, message, path, and structured fieldErrors.
7. Exact-match string role filtering without a fixed role enum.
8. Updated success and failure data-flow diagrams.
9. File-backed development H2 and in-memory test H2.
10. Approved endpoint paths and unpaginated list/filter behavior.
11. Approved technical validation limits of 2–100 characters for name and 2–50 characters for role.

## Remaining Open Questions

No remaining open questions are identified within the design-review findings or the approved API contract. Future pagination or a production database decision would require a new requirements and architecture change rather than an implementation assumption.

## Final Review Status

**Approved design findings resolved — pending human approval to proceed.**

All findings in the original design review are resolved or explicitly narrowed by approved decisions. No source code was modified. Implementation should wait for explicit approval of the updated architecture and design-review documents.
