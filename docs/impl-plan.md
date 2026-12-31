# Implementation Plan

## Implementation Overview

This plan implements Jira issue **KAN-4 — User Management REST API** using the modular monolithic Spring Boot architecture described in `docs/architecture.md`.

Implementation shall proceed only after the human approval gate identified by the design review. The plan deliberately separates decisions that can be implemented now from tasks blocked by unresolved requirements.

The implementation target is:

- Java 17
- Spring Boot
- Maven
- Spring Web
- Spring Data JPA
- H2
- Jakarta Bean Validation
- TestNG
- REST Assured

No authentication, authorization, password management, email notifications, or frontend functionality is included.

## Approval and Implementation Status

Implementation is approved under the following finalized contract:

1. Canonical email is trimmed and lowercased with a database unique constraint.
2. Updates use PATCH and modify only supplied fields.
3. Deletion is hard delete and returns 204 No Content.
4. Unique canonical-email violations return 409 Conflict for create and update operations.
5. Missing IDs return 404 for retrieve, update, and delete.
6. Errors use the approved common JSON structure.
7. Roles are unrestricted strings with exact-match filtering.
8. Endpoint paths are POST `/api/users`, GET `/api/users`, GET `/api/users/{id}`, PATCH `/api/users/{id}`, DELETE `/api/users/{id}`, and GET `/api/users?role={role}`.
9. Pagination is out of scope.
10. Technical validation limits are name 2–100 and role 2–50 characters.

Implementation is complete at source level; remaining work is code-review fix verification and release review.

## Prioritised Task List

### 1. Establish the Maven Spring Boot project structure

**Description:** Configure the Spring Boot application entry point, Maven dependencies, package structure, application properties, and test configuration.

**Files/components:**

- `pom.xml`
- `src/main/java/.../Application.java`
- `src/main/resources/application.properties`
- Main package folders for controller, service, repository, entity, DTO, and exception packages
- `src/test/java/...`

**Dependencies:** None.

**Expected outcome:** The application builds and starts with Spring Boot and H2 available. Maven test execution is configured.

**Related test cases:** Project build smoke test and application context test.

### 2. Resolve and document the implementation contract

**Description:** Convert unresolved requirements into approved API and database decisions before implementation. Record approved decisions in `docs/requirements.md` and `docs/architecture.md`.

**Files/components:**

- `docs/requirements.md`
- `docs/architecture.md`
- `docs/design-review.md`
- API request/response and error contracts

**Dependencies:** Human approval.

**Expected outcome:** A precise implementation baseline exists for update, delete, role, pagination, email uniqueness, endpoint paths, and errors.

**Related test cases:** Contract review checks; no executable test before approval.

### 3. Define the user database entity and persistence configuration

**Description:** Implement the `User` JPA entity and H2 configuration once the canonical-email decision is approved. Use a database unique constraint that matches the approved uniqueness rule.

**Files/components:**

- `User` entity
- JPA auditing configuration
- `application.properties` or `application.yml`
- H2 test configuration

**Dependencies:** Task 1 and Task 2.

**Expected outcome:** User records persist with generated IDs, required fields, timestamps, and database uniqueness matching the approved email rule.

**Related test cases:**

- Reject duplicate canonical emails
- Persist and load a valid user
- Enforce required database fields

### 4. Implement the Spring Data repository

**Description:** Create repository operations for CRUD, email uniqueness lookup, and role filtering.

**Files/components:**

- `UserRepository`

**Dependencies:** Task 3.

**Expected outcome:** Repository operations support create, find by ID, find all, filter by role, update, delete or soft-delete behavior, and canonical-email lookup.

**Related test cases:**

- Save and retrieve a user
- Find all users
- Filter users by role
- Find an existing and nonexistent ID
- Detect duplicate canonical email

### 5. Define API DTOs and validation constraints

**Description:** Create create, update, and response DTOs, plus the shared error response contract.

**Files/components:**

- `CreateUserRequest`
- `UpdateUserRequest`, or approved PATCH request equivalent
- `UserResponse`
- `ErrorResponse`
- `FieldValidationError`, if needed

**Dependencies:** Task 2.

**Expected outcome:** Requests and responses use explicit contracts separate from persistence entities. Mandatory fields and email format are enforced according to approved requirements.

**Related test cases:**

- Missing name
- Missing email
- Missing role
- Blank values
- Invalid email format
- Valid update payload
- Invalid update payload

### 6. Implement user service business logic

**Description:** Implement user creation, retrieval, listing, role filtering, update, deletion, existence checks, and duplicate-email checks.

**Files/components:**

- `UserService`
- `UserServiceImpl` or equivalent implementation class
- Custom domain exceptions

**Dependencies:** Tasks 3, 4, and 5.

**Expected outcome:** The service enforces business rules and coordinates repository operations independently of HTTP concerns.

**Related test cases:**

- Create valid user
- Reject duplicate email
- Retrieve existing and nonexistent user
- Retrieve all users
- Filter by an approved role value
- Update existing and nonexistent user
- Delete existing and nonexistent user

### 7. Implement REST controllers and HTTP mappings

**Description:** Expose the approved create, retrieve, list, filter, update, and delete endpoints with the agreed HTTP status codes.

**Files/components:**

- `UserController`
- Request and response DTOs

**Dependencies:** Tasks 5 and 6.

**Expected outcome:** REST endpoints provide stable request handling and response mapping.

**Related test cases:**

- `POST` valid user returns `201`
- `GET` user by ID returns `200`
- `GET` all users returns `200`
- `GET` role filter returns `200`
- Update existing user returns `200`
- Delete existing user returns the approved success status
- Not-found operations return `404`

### 8. Implement centralized exception handling

**Description:** Map validation, not-found, duplicate-email, constraint, malformed-request, and unexpected exceptions to consistent HTTP responses.

**Files/components:**

- `GlobalExceptionHandler`
- Custom exceptions
- Shared error DTO

**Dependencies:** Tasks 5 and 6.

**Expected outcome:** Clients receive meaningful, stable JSON errors without internal implementation details.

**Related test cases:**

- Missing fields return `400` with field details
- Invalid email returns `400`
- Duplicate email returns `409`
- Nonexistent user returns `404`
- Unexpected server failure returns `500`
- Constraint violation during concurrency returns `409` where applicable

### 9. Add unit tests

**Description:** Test service and validation behavior without unnecessary HTTP or database coupling.

**Files/components:**

- `UserServiceTest`
- DTO validation tests
- Repository mapping tests where appropriate

**Dependencies:** Tasks 5, 6, and 7.

**Expected outcome:** Business rules and validation are independently verified with fast, deterministic tests.

**Related test cases:**

- Valid create
- Duplicate create
- User not found
- Valid update
- Duplicate update
- Valid delete
- Mandatory-field validation
- Email-format validation

### 10. Add integration and REST Assured tests

**Description:** Exercise the complete application, H2 database, serialization, exception handling, and HTTP endpoints.

**Files/components:**

- Spring Boot Test classes
- TestNG REST Assured test classes
- Test database configuration

**Dependencies:** Tasks 7 and 8.

**Expected outcome:** Acceptance criteria are verified through end-to-end HTTP requests.

**Related test cases:**

- Create valid user and verify `201`
- Retrieve user by ID
- Retrieve all users
- Filter users by approved role
- Update an existing user
- Delete a user
- Reject missing fields
- Reject invalid email format
- Reject duplicate email
- Return `404` for nonexistent users
- Verify meaningful error response bodies

### 11. Add application configuration and database lifecycle setup

**Description:** Document and configure H2 behavior for tests and development, including schema generation and reset behavior.

**Files/components:**

- `application.properties` or `application.yml`
- `application-test.properties` or `application-test.yml`
- Test fixture configuration

**Dependencies:** Tasks 1 and 3.

**Expected outcome:** Tests use isolated, reproducible H2 state. Development configuration is explicit and documented.

**Related test cases:**

- Application starts successfully
- Test database resets between test methods or classes
- Persisted development data behavior is consistent

### 12. Conduct final build and acceptance verification

**Description:** Run the complete Maven build and test suite, review logs, verify traceability, and confirm no out-of-scope functionality was introduced.

**Files/components:**

- `pom.xml`
- All test and application components
- Requirements traceability matrix

**Dependencies:** Tasks 1–11.

**Expected outcome:** A complete build succeeds and all implementable acceptance criteria pass.

**Related test cases:** All acceptance criteria in `docs/requirements.md` and the approved API contract.

## Task Dependencies

```mermaid
flowchart TD
    T1[1. Maven project structure] --> T3[3. Entity and H2]
    T2[2. Resolve and approve contract] --> T3
    T2 --> T5[5. DTOs and validation]
    T3 --> T4[4. Repository]
    T4 --> T6[6. Service]
    T5 --> T6
    T5 --> T7[7. REST controller]
    T6 --> T7
    T6 --> T8[8. Exception handling]
    T5 --> T8
    T7 --> T9[9. Unit tests]
    T8 --> T9
    T7 --> T10[10. REST integration tests]
    T8 --> T10
    T1 --> T11[11. H2 configuration]
    T3 --> T11
    T9 --> T12[12. Final verification]
    T10 --> T12
    T11 --> T12
```

## Files and Components Involved

### Production Structure

- `src/main/java/com/example/userapi/UserManagementApplication.java`
- `src/main/java/com/example/userapi/controller/UserController.java`
- `src/main/java/com/example/userapi/service/UserService.java`
- `src/main/java/com/example/userapi/service/impl/UserServiceImpl.java`
- `src/main/java/com/example/userapi/repository/UserRepository.java`
- `src/main/java/com/example/userapi/entity/User.java`
- `src/main/java/com/example/userapi/dto/request/CreateUserRequest.java`
- `src/main/java/com/example/userapi/dto/request/UpdateUserRequest.java`
- `src/main/java/com/example/userapi/dto/response/UserResponse.java`
- `src/main/java/com/example/userapi/dto/response/ErrorResponse.java`
- `src/main/java/com/example/userapi/exception/GlobalExceptionHandler.java`
- `src/main/java/com/example/userapi/exception/*.java`
- `src/main/resources/application.properties`

Package names may vary if project conventions are established later, but responsibilities should remain separate.

### Test Structure

- `src/test/java/com/example/userapi/UserManagementApplicationTest.java`
- `src/test/java/com/example/userapi/service/UserServiceTest.java`
- `src/test/java/com/example/userapi/controller/UserControllerIntegrationTest.java`
- `src/test/java/com/example/userapi/repository/UserRepositoryTest.java`
- `src/test/resources/application-test.properties`

## Testing Activities

### Unit Testing

- Test service outcomes and exception types.
- Test request DTO validation and email format checks.
- Mock repository interactions without executing HTTP or database infrastructure.

### Repository Testing

- Load Spring Data JPA with H2.
- Verify CRUD operations and filtering.
- Verify canonical-email uniqueness and database constraints.

### Integration Testing

- Start the Spring Boot application context.
- Use H2 with isolated test data.
- Exercise controller, service, repository, JPA, validation, and exception handling together.

### REST Assured Testing

- Verify HTTP methods and endpoint paths.
- Verify status codes and response JSON.
- Verify field validation details and meaningful error messages.
- Verify all Jira acceptance criteria.

### Regression Checks

- Run the full Maven TestNG suite after each implementation group.
- Confirm no unrelated endpoint or scope changes were introduced.
- Confirm the build remains modular and free of unresolved compile or lint errors.

## Blockers and Risks

| Priority | Blocker or Risk | Required Action |
|---|---|---|
| Critical | Email uniqueness rule is unresolved and the review found the current database design insufficient. | Approve canonical-email storage and case policy before entity/repository implementation. |
| High | PUT/PATCH and update fields are unresolved. | Approve update semantics before creating the update DTO or update service flow. |
| High | Hard-delete/soft-delete semantics are unresolved. | Approve deletion behavior before entity deletion and API implementation. |
| High | Design review status is conditional. | Human approval is required before source implementation. |
| Medium | Allowed role values are undefined. | Do not add role enums or restricted validation until Jira clarification or approval. |
| Medium | Endpoint paths and pagination are not source-approved. | Approve or retain proposed contracts before integration tests. |
| Medium | Exact error response schema is undefined. | Define and approve the JSON structure before exception-handler implementation. |
| Medium | H2 lifecycle configuration is not finalized. | Define test reset behavior and development persistence before implementation. |
| Low | Data flows omit several failure cases. | Expand architecture flows during contract approval, but do not add implementation beyond requirements. |

## Implementation Gate

Implementation should not begin until:

1. The open requirements are approved or explicitly recorded as accepted assumptions.
2. `docs/requirements.md` and `docs/architecture.md` reflect approved decisions.
3. `docs/design-review.md` is updated from conditional to approved status.
4. Human approval is given to proceed with implementation.

Until that gate is cleared, the remaining work is limited to planning and requirements/architecture clarification.
