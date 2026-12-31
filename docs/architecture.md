# Architecture Document

## Architecture Overview

The application will use a simple modular monolithic architecture with clear separation of REST, application, persistence, and domain concerns. It is implemented as a Spring Boot application using Java 17 and Spring Data JPA.

The proposed package structure separates responsibilities:

- Controller: HTTP request handling and response mapping.
- Service: business rules and orchestration.
- Repository: database access.
- Entity: persistent user data model.
- DTO: API request and response contracts.
- Exception handling: centralized validation and error responses.

This style is appropriate for the small user-management scope and avoids unnecessary distributed-system complexity.

## Technology Decisions

- Java 17 for application implementation.
- Spring Boot for REST API infrastructure, dependency injection, and application configuration.
- Spring Web for controller endpoints and HTTP response handling.
- Spring Data JPA with Hibernate for persistence and repository operations.
- H2 as the database engine:
  - file-backed for development;
  - in-memory for automated tests;
  - no production database selection is made by this architecture.
- Jakarta Bean Validation for request validation.
- Maven for dependency and build management.
- TestNG and REST Assured for automated tests.

H2 is configured as file-backed for development and in-memory for automated tests. A production database remains outside the current requirement scope.

## Risks and Trade-offs

| Risk | Impact | Mitigation |
|---|---|---|
| Allowed role values remain unspecified. | Inconsistent role strings may be stored. | Keep roles unrestricted; add business-approved validation only after confirmation. |
| Returning all matching users can consume significant memory. | Large datasets may increase response and memory usage. | Pagination is explicitly out of scope; revisit it only after a future requirements decision. |
| A canonical email column duplicates display email data. | The service must keep both values synchronized. | Normalize email on every create and PATCH update; enforce the unique constraint on canonicalEmail. |
| Database constraint violations vary by environment. | A duplicate race could become a generic server error. | Map recognized unique-constraint violations to a dedicated 409 exception and test concurrent create/update behavior. |
| H2 may not represent a production database. | JPA behavior and operational constraints may differ later. | Limit H2 to the approved development/test scope and defer production database selection. |

## Component Responsibilities

| Component | Responsibility |
|---|---|
| `UserController` | Exposes REST endpoints, validates HTTP input, and maps service outcomes to HTTP responses. |
| `UserService` | Implements user-management rules, duplicate-email checks, and service-level validation. |
| `UserRepository` | Provides CRUD and role-filter database operations through Spring Data JPA. |
| `User` entity | Represents persisted user information and database mappings. |
| Request DTOs | Validate and transfer create/update data from API requests. |
| Response DTOs | Define stable API output and avoid exposing JPA entities directly. |
| `GlobalExceptionHandler` | Converts validation, not-found, duplicate, and unexpected exceptions into consistent API errors. |

## Component Diagram

```mermaid
flowchart LR
    Client[API Client] --> Controller[UserController]
    Controller --> Service[UserService]
    Service --> Repository[UserRepository]
    Repository --> Jpa[(Spring Data JPA)]
    Jpa --> H2[(H2 Database)]

    Controller --> Handler[GlobalExceptionHandler]
    Service --> Handler
    Repository --> Handler
```

## Data Flow

### Create User

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Service
    participant Repository
    participant H2

    Client->>Controller: POST /api/users
    Controller->>Controller: Validate CreateUserRequest
    alt Validation fails
        Controller-->>Client: 400 with fieldErrors
    else Validation succeeds
        Controller->>Service: createUser(request)
        Service->>Service: Trim and lowercase email
        Service->>Repository: Save user with canonical email
        Repository->>H2: Insert record
        alt Unique constraint succeeds
            H2-->>Repository: Persisted user
            Repository-->>Service: User entity
            Service-->>Controller: UserResponse
            Controller-->>Client: 201 Created
        else Canonical email already exists
            H2-->>Repository: Unique constraint violation
            Repository-->>Service: Map database violation
            Service-->>Controller: Duplicate email exception
            Controller-->>Client: 409 Conflict
        end
    end
```

### Retrieve and Filter Users

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Service
    participant Repository
    participant H2

    Client->>Controller: GET /api/users/{id} or GET /api/users?role={role}
    Controller->>Service: retrieveById(id) or filterByRole(role)
    Service->>Repository: findById(id) or findByRole(role)
    Repository->>H2: Execute lookup/query
    H2-->>Repository: Matching record(s)
    Repository-->>Service: Entity or empty result
    alt ID is missing
        Service-->>Controller: UserNotFoundException
        Controller-->>Client: 404 Not Found
    else Records found
        Service-->>Controller: UserResponse(s)
        Controller-->>Client: 200 OK
    else No users match role
        Controller-->>Client: 200 OK with empty list
    end
```

### PATCH Update User

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Service
    participant Repository
    participant H2

    Client->>Controller: PATCH /api/users/{id}
    Controller->>Controller: Validate supplied fields
    alt Validation fails
        Controller-->>Client: 400 with fieldErrors
    else Validation succeeds
        Controller->>Service: updateUser(id, patchRequest)
        Service->>Repository: findById(id)
        Repository->>H2: Lookup user
        alt User does not exist
            H2-->>Repository: Empty result
            Repository-->>Service: Empty
            Service-->>Controller: UserNotFoundException
            Controller-->>Client: 404 Not Found
        else User exists
            H2-->>Repository: Existing user
            Repository-->>Service: User entity
            Service->>Service: Apply only supplied fields
            Service->>Service: Canonicalize supplied email
            Service->>Repository: save(user)
            Repository->>H2: Update record
            alt Unique constraint succeeds
                H2-->>Repository: Updated user
                Repository-->>Service: User entity
                Service-->>Controller: UserResponse
                Controller-->>Client: 200 OK
            else Canonical email belongs to another user
                H2-->>Repository: Unique constraint violation
                Service-->>Controller: Duplicate email exception
                Controller-->>Client: 409 Conflict
            end
        end
    end
```

### Delete User

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Service
    participant Repository
    participant H2

    Client->>Controller: DELETE /api/users/{id}
    Controller->>Service: deleteUser(id)
    Service->>Repository: findById(id)
    Repository->>H2: Lookup user
    alt User does not exist
        H2-->>Repository: Empty result
        Service-->>Controller: UserNotFoundException
        Controller-->>Client: 404 Not Found
    else User exists
        H2-->>Repository: Existing user
        Service->>Repository: deleteById(id)
        Repository->>H2: Permanently delete record
        H2-->>Repository: Delete confirmed
        Repository-->>Service: Delete confirmed
        Service-->>Controller: Success
        Controller-->>Client: 204 No Content
    end
```

## Database Design

### User Entity

| Field | Type | Constraints |
|---|---|---|
| `id` | `BIGINT` | Primary key, generated identity |
| `name` | `VARCHAR(255)` | Not null |
| `email` | `VARCHAR(255)` | Not null, stores the supplied display email |
| `canonicalEmail` | `VARCHAR(255)` | Not null, unique; trimmed lowercase email |
| `role` | `VARCHAR(100)` | Not null |
| `createdAt` | `TIMESTAMP` | Automatically managed |
| `updatedAt` | `TIMESTAMP` | Automatically managed |

The initial design has one `User` entity and no relationships. Role is stored as an exact string because the Jira story does not define role entities or role-permission relationships.

Indexes:

- Unique index on `canonicalEmail` for database-enforced uniqueness.
- Optional index on `role` for exact-match role filtering.

On create or update, the application trims and lowercases email before storing it in `canonicalEmail`. The original display email is stored in `email`. Both create and update operations rely on the database unique constraint to prevent races and duplicate canonical email values.

## REST API Design

The following endpoint contract is approved:

| Operation | Method | Path | Success Response |
|---|---|---|---|
| Create user | `POST` | `/api/users` | `201 Created` |
| Retrieve all users | `GET` | `/api/users` | `200 OK`, all users |
| Retrieve user | `GET` | `/api/users/{id}` | `200 OK` |
| Filter by role | `GET` | `/api/users?role={role}` | `200 OK`, all exact-match users |
| Update user | `PATCH` | `/api/users/{id}` | `200 OK` |
| Delete user | `DELETE` | `/api/users/{id}` | `204 No Content` |

Pagination is not implemented. Retrieve-all and role-filter operations return all matching users in the current scope.

### Request and Response DTOs

**CreateUserRequest**

- `name`: required, nonblank, 2–100 characters.
- `email`: required, valid email format; trimmed and lowercased only for canonical storage.
- `role`: required, nonblank, 2–50 characters.

**UpdateUserRequest**

- `name`: optional; if supplied, nonblank and 2–100 characters.
- `email`: optional; if supplied, valid email format.
- `role`: optional; if supplied, nonblank and 2–50 characters.
- The update applies only supplied fields.
- An empty patch payload or a patch containing no recognized fields is rejected with `400 Bad Request`.

The name and role length limits are approved technical validation decisions. They are not Jira-originated business requirements.

**UserResponse**

- `id`
- `name`
- `email`
- `role`
- `createdAt`
- `updatedAt`

### HTTP Status Mapping

| Condition | HTTP Status |
|---|---|
| User created | `201 Created` |
| User retrieved or updated | `200 OK` |
| User deleted | `204 No Content` |
| Missing or invalid fields | `400 Bad Request` |
| Invalid email format | `400 Bad Request` |
| Duplicate canonical email | `409 Conflict` |
| Requested user ID does not exist | `404 Not Found` |

## Validation and Exception Handling

- Jakarta Bean Validation annotations enforce required fields, name and role lengths, and email format.
- The controller validates HTTP binding and DTO constraints and delegates business operations to the service.
- The service trims and lowercases email for `canonicalEmail` before create and update persistence.
- The repository and database enforce canonical-email uniqueness through a unique constraint.
- A database unique constraint violation during create or update is mapped to `409 Conflict` through a dedicated duplicate-email exception.
- `404 Not Found` is returned consistently for retrieval, PATCH update, and hard deletion when the requested ID does not exist.
- `GlobalExceptionHandler` returns this consistent JSON structure:

```json
{
  "timestamp": "2026-12-30T10:15:30Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/users",
  "fieldErrors": [
    {
      "field": "email",
      "message": "must be a valid email address"
    }
  ]
}
```

Each `fieldErrors` entry contains only `field` and `message`. `fieldErrors` is omitted or null for errors that are not field-validation errors. Validation messages must be meaningful and consistent across create and PATCH operations.

Internal exception names, stack traces, SQL text, database vendor details, and other internal implementation details must not be exposed.

## Assumptions and Finalized Contract Decisions

### Finalized Decisions

- The approved endpoint paths are `POST /api/users`, `GET /api/users`, `GET /api/users/{id}`, `PATCH /api/users/{id}`, `DELETE /api/users/{id}`, and `GET /api/users?role={role}`.
- A single modular Spring Boot application is sufficient.
- PATCH semantics apply only to supplied update fields.
- Deletion is hard deletion and returns `204 No Content`.
- Email uniqueness is enforced case-insensitively after trimming and lowercasing.
- Roles are unrestricted strings; role filtering uses exact-match comparison.
- Retrieve-all and role-filter responses return all matching users without pagination.
- Name length is approved as 2–100 characters.
- Role length is approved as 2–50 characters.
- Development H2 is file-backed and automated-test H2 is in-memory.
- The application does not require authentication or authorization.

### Remaining Open Questions

- None identified for the design-review findings or the approved API contract. Any later production-database or pagination decision would require a new requirements and architecture change.
